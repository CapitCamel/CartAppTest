package com.example.data.di

import android.content.Context
import androidx.room.Room
import com.example.data.db.AppDatabase
import com.example.data.db.dao.CartDao
import com.example.data.repository.CartRepositoryImpl
import com.example.data.repository.CatalogRepositoryImpl
import com.example.data.source.AssetsProductsDataSource
import com.example.data.source.ProductsDataSource
import com.example.domain.repository.CartRepository
import com.example.domain.repository.CatalogRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProductsBindModule {
    @Binds
    abstract fun bindProductsDataSource(impl: AssetsProductsDataSource): ProductsDataSource
    @Binds
    abstract fun bindProductsRepository(impl: CatalogRepositoryImpl): CatalogRepository
}

@Module
@InstallIn(SingletonComponent::class)
object CartModule {

    @Provides @Singleton
    fun provideCartRepository(
        db: AppDatabase,
        cartDao: CartDao,
        productsRepository: CatalogRepository
    ): CartRepository = CartRepositoryImpl(db, cartDao, productsRepository)
}

@Module
@InstallIn(SingletonComponent::class)
object ProductsProvideModule {

    @Provides @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "app.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideCartDao(db: AppDatabase) = db.cartDao()
}