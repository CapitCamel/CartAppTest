package com.example.data.source

import android.content.Context
import com.example.data.dto.CatalogRootDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject

interface ProductsDataSource {
    suspend fun loadCatalog(): CatalogRootDto
}

class AssetsProductsDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher
) : ProductsDataSource {

    override suspend fun loadCatalog(): CatalogRootDto = withContext(ioDispatcher) {
        val raw = try {
            context.assets.open("catalog.json").bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            throw IOException("Не удалось прочитать assets/catalog.json", e)
        }

        try {
            json.decodeFromString(CatalogRootDto.serializer(), raw)
        } catch (e: Exception) {
            throw IOException("Не удалось распарсить catalog.json", e)
        }
    }
}