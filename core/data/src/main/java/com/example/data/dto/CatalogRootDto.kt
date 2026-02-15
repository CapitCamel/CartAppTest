package com.example.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CatalogRootDto(
    @SerialName("catalog") val catalog: List<CatalogNodeDto> = emptyList(),
    @SerialName("products") val products: List<ProductDto> = emptyList()
)

@Serializable
data class CatalogNodeDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("image") val image: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("price") val price: Long? = null,
    @SerialName("items") val items: List<CatalogNodeDto>? = null
)

@Serializable
data class ProductDto(
    @SerialName ("id") val id: Int,
    @SerialName ("name")val name: String,
    @SerialName ("image") val image: String? = null,
    @SerialName ("price") val price: Long?,
    @SerialName ("description") val description: String? = null
)
