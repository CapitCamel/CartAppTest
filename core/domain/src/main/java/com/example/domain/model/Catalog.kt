package com.example.domain.model

sealed interface CatalogNode {
    val id: Int
    val name: String
    val image: String?
    val description: String?
}

data class CatalogCategory(
    override val id: Int,
    override val name: String,
    override val image: String?,
    override val description: String?,
    val children: List<CatalogNode>
) : CatalogNode

data class CatalogProduct(
    override val id: Int,
    override val name: String,
    override val image: String?,
    override val description: String?,
    val price: Long
) : CatalogNode

data class Catalog(
    val rootCategories: List<CatalogCategory>,
    val products: List<Product>
)

data class Product(
    val id: Int,
    val name: String,
    val image: String,
    val price: Long,
    val description: String
)
