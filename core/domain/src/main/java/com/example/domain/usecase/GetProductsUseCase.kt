package com.example.domain.usecase

import com.example.domain.model.Product
import com.example.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repository: CatalogRepository
) {
    operator fun invoke(): Flow<List<Product>> = repository.observeProducts()
}