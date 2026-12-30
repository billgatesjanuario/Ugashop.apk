package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.model.OrderRecord
import com.example.model.Product
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeDocId(rawId: String): String {
        val cleaned = rawId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { "doc_${System.currentTimeMillis()}" }
    }

    fun observeActiveListings(): Flow<List<CloudListing>> = flow {
        val uid = requireUserId()
        val path = "listings"
        emitAll(
            db.collection(path)
                .whereEqualTo("marketStatus", "ACTIVE")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun queryActiveListingsInCity(city: String): Result<List<CloudListing>> {
        val path = "listings"
        return try {
            requireUserId()
            val snap = db.collection(path)
                .whereEqualTo("marketStatus", "ACTIVE")
                .whereEqualTo("city", city)
                .get()
                .await()
            val list = snap.toObjects(
                CloudListing::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun seedInitialCatalogIfEmpty(products: List<Product>): Result<Unit> {
        val path = "listings"
        return try {
            val uid = requireUserId()
            val existing = db.collection(path)
                .whereEqualTo("marketStatus", "ACTIVE")
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) return Result.success(Unit)

            val batch = db.batch()
            products.take(40).forEach { product ->
                val docId = sanitizeDocId(product.id)
                val ref = db.collection(path).document(docId)
                batch.set(ref, CloudListing.toCreateMap(product, sellerId = uid))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addListing(product: Product): Result<String> {
        var docPath = "listings"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(product.id)
            val docRef = db.collection("listings").document(docId)
            docPath = docRef.path
            docRef.set(CloudListing.toCreateMap(product, sellerId = uid)).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteListing(listingId: String): Result<Unit> {
        val cleanId = sanitizeDocId(listingId)
        val docPath = "listings/$cleanId"
        return try {
            requireUserId()
            db.document(docPath).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user profile stream." }
        val docPath = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docPath)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertUserProfile(profile: UserProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            val cleanName = profile.buyerName.trim().take(80).ifEmpty { "Ugashop Buyer" }
            val cleanShop = profile.shopName.trim().take(80).ifEmpty { "Kampala Deals Hub" }
            val cleanPhone = profile.whatsappNumber.trim().take(30)
            val cleanSelectedLoc = profile.selectedLocation.trim().take(80).ifEmpty { "Kampala, Uganda" }
            val cleanCity = profile.currentCity.trim().take(60).ifEmpty { "Kampala" }

            if (!existing.exists()) {
                val createMap = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "shopName" to cleanShop,
                    "whatsappNumber" to cleanPhone,
                    "selectedLocation" to cleanSelectedLoc,
                    "currentCity" to cleanCity,
                    "notificationsEnabled" to profile.notificationsEnabled,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "displayName" to cleanName,
                    "shopName" to cleanShop,
                    "whatsappNumber" to cleanPhone,
                    "selectedLocation" to cleanSelectedLoc,
                    "currentCity" to cleanCity,
                    "notificationsEnabled" to profile.notificationsEnabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserLikes(userId: String): Flow<List<UserLikeDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user likes stream." }
        val path = "users/$uid/likes"
        emitAll(
            db.collection("users").document(uid).collection("likes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserLikeDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleLike(product: Product, currentlyLiked: Boolean): Result<Unit> {
        val docId = sanitizeDocId(product.id)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/likes/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("likes").document(docId)
            docPath = docRef.path
            if (currentlyLiked) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "productId" to product.id.take(128).ifEmpty { docId },
                    "title" to product.name.trim().take(120).ifEmpty { "Liked Item" },
                    "compareKey" to product.compareKey.trim().take(80).ifEmpty { docId },
                    "category" to product.category.trim().take(50).ifEmpty { "Electronics" },
                    "priceUgx" to product.priceUgx.coerceIn(0L, 500_000_000L),
                    "shopName" to product.shopName.trim().take(80).ifEmpty { "Ugashop" },
                    "locationArea" to product.locationArea.trim().take(80).ifEmpty { "Kampala" },
                    "city" to product.city.trim().take(60).ifEmpty { "Kampala" },
                    "imageUrl" to (product.imageUrls.firstOrNull() ?: "").take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlyLiked) OperationType.DELETE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeArrivalNotifications(userId: String): Flow<List<ArrivalNotificationDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user notifications stream." }
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ArrivalNotificationDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveArrivalNotification(
        title: String,
        body: String,
        originCity: String,
        arrivedCity: String,
        nearbyArea: String,
        matchedProductId: String,
        matchedCategory: String,
        distanceKm: Double,
        imageUrl: String,
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notifications"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("notifications").document()
            docPath = docRef.path
            val payload = mapOf(
                "title" to title.trim().take(140).ifEmpty { "Nearby deal in $arrivedCity" },
                "body" to body.trim().take(400).ifEmpty { "Check nearby shops in $nearbyArea." },
                "originCity" to originCity.trim().take(60),
                "arrivedCity" to arrivedCity.trim().take(60).ifEmpty { "Kampala" },
                "nearbyArea" to nearbyArea.trim().take(80).ifEmpty { arrivedCity },
                "matchedProductId" to matchedProductId.trim().take(128),
                "matchedCategory" to matchedCategory.trim().take(50),
                "distanceKm" to distanceKm.coerceIn(0.0, 2000.0),
                "imageUrl" to imageUrl.trim().take(500),
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val cleanId = sanitizeDocId(notificationId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notifications/$cleanId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("notifications").document(cleanId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "read" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserOrders(userId: String): Flow<List<UserOrderDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user orders stream." }
        val path = "users/$uid/orders"
        emitAll(
            db.collection("users").document(uid).collection("orders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserOrderDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveOrder(order: OrderRecord, deliveryCity: String): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("orders").document()
            docPath = docRef.path
            val payload = mapOf(
                "itemsSummary" to order.itemsSummary.trim().take(400).ifEmpty { "Ugashop Order" },
                "totalUgx" to order.totalUgx.coerceIn(1L, 500_000_000L),
                "paymentMethod" to order.paymentMethod.label.take(40),
                "status" to order.status.trim().take(80).ifEmpty { "Confirmed" },
                "deliveryCity" to deliveryCity.trim().take(60).ifEmpty { "Kampala" },
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
