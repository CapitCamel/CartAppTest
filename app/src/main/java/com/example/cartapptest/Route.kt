package com.example.cartapptest

sealed class Route(val path: String) {
    data object Catalog : Route("catalog")
    data object Cart : Route("cart")
}