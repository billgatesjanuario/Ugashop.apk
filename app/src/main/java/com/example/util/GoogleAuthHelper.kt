package com.example.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "UgashopAuth"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

object GoogleAuthHelper {

    private fun resolveWebClientId(context: Context): String? {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (resId == 0) return null
        return runCatching { context.getString(resId) }
            .getOrNull()
            ?.takeIf { it.isNotBlank() && !it.startsWith("REPLACE") }
    }

    private fun ensureFirebaseReady(context: Context): Boolean {
        if (FirebaseApp.getApps(context).isEmpty()) {
            runCatching { FirebaseApp.initializeApp(context) }
        }
        return FirebaseApp.getApps(context).isNotEmpty()
    }

    fun attemptAutoSignIn(
        context: Context,
        credentialManager: CredentialManager,
        scope: CoroutineScope,
        onAuthSuccess: (FirebaseUser?) -> Unit,
        onUnauthenticated: () -> Unit,
    ) {
        if (!ensureFirebaseReady(context)) {
            onUnauthenticated()
            return
        }
        // Keep previously signed-in Google account permanently logged in until explicit Logout
        val current = runCatching { Firebase.auth.currentUser }.getOrNull()
        if (current != null) {
            onAuthSuccess(current)
            return
        }
        val activity = context.findActivity() ?: run {
            onUnauthenticated()
            return
        }
        val clientId = resolveWebClientId(context) ?: run {
            onUnauthenticated()
            return
        }

        scope.launch {
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(true)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(true)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val cred = credentialManager.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    val result = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .await()
                    onAuthSuccess(result.user)
                } else {
                    onUnauthenticated()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                onUnauthenticated()
            }
        }
    }

    fun validateExactGoogleAccount(expectedEmail: String?, selectedEmail: String?): String? {
        val expected = expectedEmail?.trim()?.takeIf { it.isNotBlank() } ?: return null
        val selected = selectedEmail?.trim().orEmpty()
        return if (selected.equals(expected, ignoreCase = true)) {
            null
        } else {
            "Please sign in with the exact Google account you used to sign up ($expected)."
        }
    }

    fun onGoogleSignInClicked(
        context: Context,
        credentialManager: CredentialManager,
        scope: CoroutineScope,
        expectedEmail: String? = null,
        onAuthSuccess: (FirebaseUser?) -> Unit,
        onAuthError: (String) -> Unit,
        onAuthCancelled: () -> Unit = {},
    ) {
        if (!ensureFirebaseReady(context)) {
            onAuthError("Google Sign-In is unavailable offline or on this device. Use Phone Sign Up / Sign In above or Continue as Guest.")
            return
        }
        // If Firebase already holds a valid user session matching the expected account, immediately restore it
        val existingUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        var hadCachedMismatch = false
        if (existingUser != null) {
            val mismatchError = validateExactGoogleAccount(expectedEmail, existingUser.email)
            if (mismatchError == null) {
                onAuthSuccess(existingUser)
                return
            } else {
                // Mismatched cached user — clear it before opening the account picker
                hadCachedMismatch = true
                runCatching { Firebase.auth.signOut() }
            }
        }
        val activity = context.findActivity() ?: run {
            onAuthError("Unable to open Google account picker from this screen. Please try again.")
            return
        }
        val clientId = resolveWebClientId(context) ?: run {
            onAuthError("Google Web Client ID is missing in build config. Use Phone Sign Up / Sign In above.")
            return
        }

        scope.launch {
            try {
                // Clear Credential Manager state only when recovering from a mismatched cached session
                if (hadCachedMismatch) {
                    runCatching {
                        withContext(NonCancellable) {
                            credentialManager.clearCredentialState(ClearCredentialStateRequest())
                        }
                    }
                }

                // Primary: explicit "Sign in / Sign up with Google" sheet (supports new + existing accounts)
                val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
                val primaryRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(signInOption)
                    .build()

                val cred = try {
                    credentialManager.getCredential(activity, primaryRequest).credential
                } catch (e: GetCredentialCancellationException) {
                    throw e
                } catch (e: CancellationException) {
                    throw e
                } catch (primaryEx: Throwable) {
                    Log.w(AUTH_TAG, "GetSignInWithGoogleOption fallback triggered: ${primaryEx.message}")
                    val fallbackOption = GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(clientId)
                        .setAutoSelectEnabled(false)
                        .build()
                    val fallbackRequest = GetCredentialRequest.Builder()
                        .addCredentialOption(fallbackOption)
                        .build()
                    credentialManager.getCredential(activity, fallbackRequest).credential
                }

                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleCredential = GoogleIdTokenCredential.createFrom(cred.data)
                    val mismatchError = validateExactGoogleAccount(expectedEmail, googleCredential.id)
                    if (mismatchError != null) {
                        withContext(NonCancellable) {
                            runCatching {
                                credentialManager.clearCredentialState(ClearCredentialStateRequest())
                            }
                        }
                        onAuthError(mismatchError)
                        return@launch
                    }
                    val token = googleCredential.idToken
                    val result = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .await()
                    onAuthSuccess(result.user)
                } else {
                    onAuthError("Google returned an unexpected sign-in response. Try again or use Phone Sign Up.")
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w(AUTH_TAG, "Google Sign-In cancelled: ${e.message}")
                onAuthCancelled()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.e(AUTH_TAG, "Google Sign-In failed", e)
                val msg = e.message.orEmpty()
                val cls = e.javaClass.simpleName
                val friendly = when {
                    msg.contains("NoCredential", ignoreCase = true) ||
                        cls.contains("NoCredential", ignoreCase = true) ->
                        "No Google account is signed in on this phone. Add a Google account in Android Settings, or create your Ugashop account with Phone above."
                    msg.contains("network", ignoreCase = true) ||
                        msg.contains("7:", ignoreCase = true) ->
                        "Network error while contacting Google. Check your internet connection or use Phone Sign Up above."
                    msg.contains("developer error", ignoreCase = true) ||
                        msg.contains("10:", ignoreCase = true) ||
                        msg.contains("28444", ignoreCase = true) ||
                        msg.contains("Calling package", ignoreCase = true) ->
                        "Google Play Services could not verify this APK signature on your device. Please use Phone Sign Up / Sign In above (stays logged in permanently)."
                    else -> e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Could not sign in with Google. Please check your connection or use Phone Sign Up / Sign In above."
                }
                onAuthError(friendly)
            }
        }
    }

    fun signOut(
        credentialManager: CredentialManager,
        scope: CoroutineScope,
        onSignOutComplete: () -> Unit = {},
    ) {
        scope.launch {
            withContext(NonCancellable) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
                } finally {
                    runCatching { Firebase.auth.signOut() }
                    onSignOutComplete()
                }
            }
        }
    }
}
