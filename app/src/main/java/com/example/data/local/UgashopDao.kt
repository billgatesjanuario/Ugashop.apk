package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UgashopDao {
    @Query("SELECT * FROM posted_products ORDER BY createdAtMillis DESC")
    fun observePostedProducts(): Flow<List<PostedProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostedProduct(product: PostedProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostedProducts(products: List<PostedProductEntity>)

    @Query("DELETE FROM posted_products WHERE id = :productId")
    suspend fun deletePostedProduct(productId: String)

    @Query("SELECT * FROM cart_entries")
    fun observeCartEntries(): Flow<List<CartEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartEntry(entry: CartEntryEntity)

    @Query("DELETE FROM cart_entries WHERE productId = :productId")
    suspend fun deleteCartEntry(productId: String)

    @Query("DELETE FROM cart_entries")
    suspend fun clearCart()

    @Query("SELECT * FROM favorites")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE productId = :productId")
    suspend fun deleteFavorite(productId: String)

    @Query("SELECT * FROM user_prefs WHERE id = 1")
    fun observeUserPrefs(): Flow<UserPrefsEntity?>

    @Query("SELECT * FROM user_prefs WHERE id = 1")
    suspend fun getUserPrefsOnce(): UserPrefsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserPrefs(prefs: UserPrefsEntity)
}
