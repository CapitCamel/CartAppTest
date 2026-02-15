package com.example.cart.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.usecase.ClearCartUseCase
import com.example.domain.usecase.DecCartQtyUseCase
import com.example.domain.usecase.IncCartQtyUseCase
import com.example.domain.usecase.ObserveCartUseCase
import com.example.domain.usecase.RemoveFromCartUseCase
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
class CartViewModel @Inject constructor(
    private val observeCart: ObserveCartUseCase,
    private val inc: IncCartQtyUseCase,
    private val dec: DecCartQtyUseCase,
    private val remove: RemoveFromCartUseCase,
    private val clear: ClearCartUseCase
) : ViewModel() {

    val state: StateFlow<CartUiState> =
        observeCart()
            .map { CartUiState(isLoading = false, items = it) }
            .onStart { emit(CartUiState(isLoading = true)) }
            .catch { emit(CartUiState(isLoading = false, items = emptyList())) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartUiState())

    fun onPlus(id: Int) = viewModelScope.launch { inc(id) }
    fun onMinus(id: Int) = viewModelScope.launch { dec(id) }
    fun onRemove(id: Int) = viewModelScope.launch { remove(id) }
    fun onClear() = viewModelScope.launch { clear() }
}