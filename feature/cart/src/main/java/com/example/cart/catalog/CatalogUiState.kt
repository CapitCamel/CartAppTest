package com.example.cart.catalog

import com.example.domain.model.Product

sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Content(val products: List<Product>): CatalogUiState
    data class Error(val message: String): CatalogUiState
}