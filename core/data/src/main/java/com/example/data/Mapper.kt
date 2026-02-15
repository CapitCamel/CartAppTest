package com.example.data

import com.example.data.dto.CatalogNodeDto
import com.example.data.dto.CatalogRootDto
import com.example.data.dto.ProductDto
import com.example.domain.model.Product

fun ProductDto.toDomain(): Product {
    return Product(
        id = id,
        name = name,
        image = image.orEmpty(),
        price = price.orDefault(),
        description = description.orEmpty()
    )
}

fun CatalogRootDto.toAllProductsDomain(): List<Product> {
    val fromCatalog = catalog.flatMap { it.flattenLeafProducts() }
    val fromRoot = products.map { it.toDomain() }

    return (fromCatalog + fromRoot)
        .distinctBy { it.id }
}

private fun CatalogNodeDto.flattenLeafProducts(): List<Product> {
    val children = items.orEmpty()
    if (children.isNotEmpty()) {
        return children.flatMap { it.flattenLeafProducts() }
    }

    val p = price ?: return emptyList()

    return listOf(
        Product(
            id = id,
            name = name,
            image = image.orEmpty(),
            description = description.orEmpty(),
            price = p
        )
    )
}