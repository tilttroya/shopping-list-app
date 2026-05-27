package com.shopping.app.domain.model

data class ShoppingList(
    val id: Int,
    val name: String,
    val createdAt: String,
    val itemCount: Int
)

data class Item(
    val id: Int,
    val listId: Int,
    val name: String,
    val quantity: Double,
    val unit: String,
    val isChecked: Boolean,
    val createdAt: String
)

data class User(
    val token: String,
    val userId: Int,
    val email: String
)
