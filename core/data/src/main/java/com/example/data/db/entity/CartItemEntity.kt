package com.example.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cart_items",
    indices = [Index("updatedAt")]
)
data class CartItemEntity(
    @PrimaryKey val productId: Int,
    val quantity: Int,
    val createdAt: Long,
    val updatedAt: Long
)