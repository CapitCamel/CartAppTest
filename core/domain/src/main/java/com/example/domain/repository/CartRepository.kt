package com.example.domain.repository

import com.example.domain.model.CartItem
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observeCart(): Flow<List<CartItem>>
    fun observeCartCount(): Flow<Int>
    suspend fun add(productId: Int)
    suspend fun inc(productId: Int)
    suspend fun dec(productId: Int)
    suspend fun remove(productId: Int)
    suspend fun clear()
}