package com.example.domain.usecase

import com.example.domain.repository.CartRepository
import javax.inject.Inject


class AddToCartUseCase @Inject constructor(private val repository: CartRepository) {
    suspend operator fun invoke(productId: Int) = repository.add(productId)
}