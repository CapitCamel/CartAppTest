package com.example.data.repository

import com.example.data.source.ProductsDataSource
import com.example.data.toAllProductsDomain
import com.example.domain.model.Product
import com.example.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

class CatalogRepositoryImpl @Inject constructor(
    private val dataSource: ProductsDataSource
): CatalogRepository {
    private val mutex = Mutex()
    private var cache: List<Product>? = null

    override fun observeProducts(): Flow<List<Product>> = flow {
        emit(loadOnce())
    }

    private suspend fun loadOnce(): List<Product> {
        cache?.let { return it }

        return mutex.withLock {
            cache?.let { return it }

            val dto = dataSource.loadCatalog()
            val products = dto.toAllProductsDomain()

            cache = products
            products
        }
    }
}