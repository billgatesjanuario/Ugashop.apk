package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.model.AuthProvider
import com.example.model.RegisteredAccount
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LowestPriceBg
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.ui.theme.UgashopSurfaceVariant
import com.example.util.FormatUtils
import com.example.util.GoogleAuthHelper
import com.google.firebase.auth.FirebaseUser

@Composable
fun AuthScreen(
    authNotice: String?,
    savedAccount: RegisteredAccount? = null,
    onAuthSuccess: (FirebaseUser?) -> Unit,
    onLocalSignUp: (fullName: String, phone: String, password: String) -> Unit = { _, _, _ -> },
    onLocalSignIn: (phone: String, password: String) -> Unit = { _, _ -> },
    onContinueAsGuest: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val hasExistingPhoneAccount = savedAccount != null &&
        savedAccount.provider == AuthProvider.PHONE &&
        savedAccount.phone.isNotBlank()
    val hasExistingGoogleAccount = savedAccount != null &&
        savedAccount.provider == AuthProvider.GOOGLE &&
        savedAccount.email.isNotBlank()
    val hasExistingAccount = hasExistingPhoneAccount || hasExistingGoogleAccount
    var isSignUpMode by rememberSaveable(hasExistingAccount) {
        mutableStateOf(!hasExistingAccount)
    }
    var fullNameInput by rememberSaveable { mutableStateOf("") }
    var phoneInput by rememberSaveable(savedAccount?.phone) {
        mutableStateOf(if (hasExistingPhoneAccount) savedAccount?.phone.orEmpty() else "")
    }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    fun submitPhoneAuth() {
        authError = null
        val digits = phoneInput.filter { it.isDigit() }
        val normalizedPhone = FormatUtils.normalizeUgandanPhone(phoneInput).takeLast(9)
        if (isSignUpMode) {
            val cleanName = fullNameInput.trim()
            if (cleanName.length < 2) {
                authError = "Please enter your full name (at least 2 characters)."
                return
            }
            if (digits.length < 9) {
                authError = "Please enter a valid Ugandan phone number (e.g. 0772 123 456)."
                return
            }
            if (passwordInput.length < 4) {
                authError = "Please choose a password with at least 4 characters."
                return
            }
            onLocalSignUp(cleanName, normalizedPhone, passwordInput)
        } else {
            if (digits.length < 9) {
                authError = "Please enter your phone number."
                return
            }
            if (passwordInput.isBlank()) {
                authError = "Please enter your password."
                return
            }
            if (savedAccount == null || savedAccount.phone.isBlank()) {
                authError = "No account found on this phone yet. Tap Sign Up to create your Ugashop account."
                return
            }
            val savedDigits = FormatUtils.normalizeUgandanPhone(savedAccount.phone).takeLast(9)
            if (savedDigits != normalizedPhone || savedAccount.password != passwordInput) {
                authError = "Incorrect phone number or password. Check your details or tap Sign Up."
                return
            }
            onLocalSignIn(normalizedPhone, passwordInput)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("auth_screen"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val topWave = Path().apply {
                moveTo(w * 0.62f, 0f)
                cubicTo(w * 0.78f, h * 0.08f, w * 0.90f, h * 0.14f, w, h * 0.19f)
                lineTo(w, 0f)
                close()
            }
            drawPath(
                path = topWave,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFACC15).copy(alpha = 0.28f),
                        UgashopOrange.copy(alpha = 0.65f),
                        Color(0xFFE11D24).copy(alpha = 0.75f),
                    ),
                    start = Offset(w * 0.62f, 0f),
                    end = Offset(w, h * 0.19f),
                ),
            )

            val bottomWave = Path().apply {
                moveTo(0f, h * 0.90f)
                cubicTo(w * 0.25f, h * 0.97f, w * 0.68f, h * 0.94f, w, h * 0.87f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = bottomWave,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFE11D24).copy(alpha = 0.85f),
                        UgashopOrange.copy(alpha = 0.75f),
                        Color(0xFFFACC15).copy(alpha = 0.45f),
                    ),
                ),
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .testTag("auth_list"),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                UgashopVectorBagLogo(modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = UgashopOrange, fontWeight = FontWeight.ExtraBold)) {
                            append("Uga")
                        }
                        withStyle(SpanStyle(color = UgashopInk, fontWeight = FontWeight.ExtraBold)) {
                            append("shop")
                        }
                    },
                    fontFamily = PlusJakartaSans,
                    fontSize = 28.sp,
                    letterSpacing = (-0.6).sp,
                )
                Text(
                    text = "M A R K E T P L A C E",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                    color = UgashopMuted,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Welcome to Ugashop",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = UgashopInk,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Create an account or sign in once with Phone or Google — your account stays logged in until you choose to log out.",
                    style = MaterialTheme.typography.bodySmall,
                    color = UgashopMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (!authNotice.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LowestPriceBg,
                        border = BorderStroke(1.dp, LowestPriceGreen.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = LowestPriceGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = authNotice,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = LowestPriceGreen,
                            )
                        }
                    }
                }
            }

            if (!authError.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFEE2E2),
                        border = BorderStroke(1.dp, DangerRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("auth_error_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = DangerRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = authError ?: "",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = DangerRed,
                            )
                        }
                    }
                }
            }

            // Phone Sign Up / Sign In Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = UgashopSurface,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, UgashopBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Segmented Sign Up / Sign In Tabs
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = UgashopSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Surface(
                                    onClick = {
                                        isSignUpMode = true
                                        authError = null
                                    },
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (isSignUpMode) UgashopOrange else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("auth_mode_signup"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Sign Up",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSignUpMode) Color.White else UgashopMuted,
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        isSignUpMode = false
                                        authError = null
                                    },
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (!isSignUpMode) UgashopOrange else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("auth_mode_signin"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Sign In",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (!isSignUpMode) Color.White else UgashopMuted,
                                        )
                                    }
                                }
                            }
                        }

                        if (isSignUpMode) {
                            OutlinedTextField(
                                value = fullNameInput,
                                onValueChange = { fullNameInput = it },
                                label = { Text("Full Name") },
                                placeholder = { Text("e.g. Januario Kato") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = UgashopOrange,
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = UgashopOrange,
                                    unfocusedBorderColor = UgashopBorder,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_name_input"),
                            )
                        }

                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("Phone Number") },
                            placeholder = { Text("e.g. 0772 123 456") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Phone,
                                    contentDescription = null,
                                    tint = UgashopOrange,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = UgashopOrange,
                                unfocusedBorderColor = UgashopBorder,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_phone_input"),
                        )

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text("Password") },
                            placeholder = { Text(if (isSignUpMode) "At least 4 characters" else "Enter your password") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = UgashopOrange,
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showPassword) "Hide password" else "Show password",
                                        tint = UgashopMuted,
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = UgashopOrange,
                                unfocusedBorderColor = UgashopBorder,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input"),
                        )

                        Button(
                            onClick = { submitPhoneAuth() },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = UgashopOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("phone_auth_submit_button"),
                        ) {
                            Text(
                                text = if (isSignUpMode) "Create Ugashop Account" else "Sign In with Phone",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Google Sign-In + Guest Options
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = UgashopBorder)
                    Text(
                        text = "or continue with",
                        style = MaterialTheme.typography.bodySmall,
                        color = UgashopMuted,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = UgashopBorder)
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!isSignUpMode && hasExistingGoogleAccount) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LowestPriceBg,
                        border = BorderStroke(1.dp, LowestPriceGreen.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("auth_registered_google_hint"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = LowestPriceGreen,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Use your Google account: ${savedAccount?.email}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = LowestPriceGreen,
                            )
                        }
                    }
                }

                Surface(
                    onClick = {
                        if (!isLoading) {
                            isLoading = true
                            authError = null
                            val expectedGoogleEmail = if (!isSignUpMode && hasExistingGoogleAccount) {
                                savedAccount?.email
                            } else {
                                null
                            }
                            GoogleAuthHelper.onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                expectedEmail = expectedGoogleEmail,
                                onAuthSuccess = { user ->
                                    isLoading = false
                                    onAuthSuccess(user)
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    authError = msg
                                },
                                onAuthCancelled = {
                                    isLoading = false
                                },
                            )
                        }
                    },
                    shape = RoundedCornerShape(50),
                    shadowElevation = 4.dp,
                    color = UgashopSurface,
                    border = BorderStroke(1.dp, UgashopBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_signin_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFE11D24), UgashopOrange, Color(0xFFFF8F3D))
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(24.dp),
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White,
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        GoogleGVectorIcon(modifier = Modifier.size(17.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isSignUpMode) "Sign up with Google" else "Sign in with Google",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onContinueAsGuest,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, UgashopBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("continue_guest_button"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = UgashopMuted,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Continue as Guest",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = UgashopInk,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = UgashopMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Feature highlights card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = UgashopPeachSoft,
                    border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AuthFeatureRow(
                            icon = Icons.Filled.LocationOn,
                            title = "Travel-Aware Deal Alerts",
                            subtitle = "Like an item in Rubirizi, arrive in Kampala, and get alerts for nearby shops selling it.",
                        )
                        AuthFeatureRow(
                            icon = Icons.Filled.NotificationsActive,
                            title = "Offline Likes & Instant Search",
                            subtitle = "Search any town or market across Uganda and save your favorite deals offline.",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = UgashopOrange,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp),
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = UgashopInk,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = UgashopMuted,
            )
        }
    }
}

@Composable
private fun GoogleGVectorIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.2f
        val inset = stroke / 2f
        val arcSize = Size(w - stroke, h - stroke)
        val tl = Offset(inset, inset)

        drawArc(Color(0xFFEA4335), startAngle = -145f, sweepAngle = 100f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
        drawArc(Color(0xFFFBBC05), startAngle = 135f, sweepAngle = 80f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
        drawArc(Color(0xFF34A853), startAngle = 45f, sweepAngle = 90f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
        drawArc(Color(0xFF4285F4), startAngle = -45f, sweepAngle = 90f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(w * 0.52f, h * 0.50f),
            end = Offset(w * 0.90f, h * 0.50f),
            strokeWidth = stroke * 0.95f,
            cap = StrokeCap.Round,
        )
    }
}
