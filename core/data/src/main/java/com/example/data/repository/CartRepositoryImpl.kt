package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.db.AppDatabase
import com.example.data.db.dao.CartDao
import com.example.data.db.entity.CartItemEntity
import com.example.domain.model.CartItem
import com.example.domain.repository.CartRepository
import com.example.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val db: AppDatabase,
    private val cartDao: CartDao,
    private val productsRepository: CatalogRepository
): CartRepository  {
    override fun observeCart(): Flow<List<CartItem>> =
        combine(cartDao.observeAll(), productsRepository.observeProducts()) { entities, products ->
            val byId = products.associateBy { it.id }

            entities.mapNotNull { e ->
                val p = byId[e.productId] ?: return@mapNotNull null
                CartItem(product = p, quantity = e.quantity)
            }
        }.distinctUntilChanged()

    override fun observeCartCount(): Flow<Int> =
        cartDao.observeTotalCount().distinctUntilChanged()

    override suspend fun add(productId: Int) = inc(productId)

    override suspend fun inc(productId: Int) {
        db.withTransaction {
            val now = System.currentTimeMillis()
            val updated = cartDao.incExisting(productId, now)
            if (updated == 0) {
                cartDao.upsert(
                    CartItemEntity(
                        productId = productId,
                        quantity = 1,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        }
    }

    override suspend fun dec(productId: Int) {
        db.withTransaction {
            val now = System.currentTimeMillis()
            val updated = cartDao.decExistingIfMoreThanOne(productId, now)
            if (updated == 0) {
                cartDao.deleteIfLast(productId)
            }
        }
    }

    override suspend fun remove(productId: Int) {
        cartDao.delete(productId)
    }

    override suspend fun clear() {
        cartDao.clear()
    }

}