package com.example.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.db.entity.CartItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CartItemEntity>>

    @Query("SELECT COALESCE(SUM(quantity), 0) FROM cart_items")
    fun observeTotalCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE productId = :id")
    suspend fun delete(id: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clear()

    @Query("UPDATE cart_items SET quantity = quantity + 1, updatedAt = :now WHERE productId = :id")
    suspend fun incExisting(id: Int, now: Long): Int

    @Query("UPDATE cart_items SET quantity = quantity - 1, updatedAt = :now WHERE productId = :id AND quantity > 1")
    suspend fun decExistingIfMoreThanOne(id: Int, now: Long): Int

    @Query("DELETE FROM cart_items WHERE productId = :id AND quantity <= 1")
    suspend fun deleteIfLast(id: Int): Int
}