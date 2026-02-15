package com.example.cart.cart

import com.example.domain.model.CartItem

data class CartUiState(
    val isLoading: Boolean = true,
    val items: List<CartItem> = emptyList()
) {
    val total: Long get() = items.sumOf { it.lineTotal }
    val totalCount: Int get() = items.sumOf { it.quantity }
    val isEmpty: Boolean get() = items.isEmpty()
}