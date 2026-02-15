package com.example.cart.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Product
import com.example.domain.usecase.AddToCartUseCase
import com.example.domain.usecase.GetProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase,
    private val addToCart: AddToCartUseCase
) : ViewModel() {
    val uiState: StateFlow<CatalogUiState> =
        getProductsUseCase()
            .map< List<Product>, CatalogUiState> { products ->
                CatalogUiState.Content(products)
            }
            .onStart { emit(CatalogUiState.Loading) }
            .catch { e ->
                emit(CatalogUiState.Error(e.message ?: "Ошибка загрузки каталога"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Companion.WhileSubscribed(5_000),
                initialValue = CatalogUiState.Loading
            )

    fun onAddToCart(productId: Int) {
        viewModelScope.launch {
            addToCart(productId)
        }
    }
}