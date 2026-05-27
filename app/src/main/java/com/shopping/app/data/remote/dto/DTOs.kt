package com.shopping.app.data.remote.dto

import com.google.gson.annotations.SerializedName

// ── Auth ──────────────────────────────────────────────
data class RegisterRequest(val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class AuthResponse(val token: String, val userId: Int, val email: String)

// ── Lists ─────────────────────────────────────────────
data class CreateListRequest(val name: String)

data class ShoppingListDto(
    val id: Int,
    val name: String,
    val createdAt: String,
    val itemCount: Int
)

// ── Items ─────────────────────────────────────────────
data class CreateItemRequest(
    val name: String,
    val quantity: Double = 1.0,
    val unit: String = "шт"
)

data class UpdateItemRequest(
    val name: String? = null,
    val quantity: Double? = null,
    val unit: String? = null,
    @SerializedName("isChecked") val isChecked: Boolean? = null
)

data class ItemDto(
    val id: Int,
    val listId: Int,
    val name: String,
    val quantity: Double,
    val unit: String,
    @SerializedName("isChecked") val isChecked: Boolean,
    val createdAt: String
)

// ── General ───────────────────────────────────────────
data class SuccessResponse(val message: String)
data class ErrorResponse(val message: String)
