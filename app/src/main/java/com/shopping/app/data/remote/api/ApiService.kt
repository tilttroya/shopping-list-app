package com.shopping.app.data.remote.api

import com.shopping.app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────────
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    // ── Lists ─────────────────────────────────────────────
    @GET("api/v1/lists")
    suspend fun getLists(@Header("Authorization") token: String): Response<List<ShoppingListDto>>

    @GET("api/v1/lists")
    suspend fun searchLists(
        @Header("Authorization") token: String,
        @Query("search") query: String
    ): Response<List<ShoppingListDto>>

    @POST("api/v1/lists")
    suspend fun createList(
        @Header("Authorization") token: String,
        @Body request: CreateListRequest
    ): Response<ShoppingListDto>

    @PUT("api/v1/lists/{id}")
    suspend fun updateList(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: CreateListRequest
    ): Response<SuccessResponse>

    @DELETE("api/v1/lists/{id}")
    suspend fun deleteList(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<SuccessResponse>

    // ── Items ─────────────────────────────────────────────
    @GET("api/v1/lists/{listId}/items")
    suspend fun getItems(
        @Header("Authorization") token: String,
        @Path("listId") listId: Int
    ): Response<List<ItemDto>>

    @POST("api/v1/lists/{listId}/items")
    suspend fun createItem(
        @Header("Authorization") token: String,
        @Path("listId") listId: Int,
        @Body request: CreateItemRequest
    ): Response<ItemDto>

    @PUT("api/v1/items/{itemId}")
    suspend fun updateItem(
        @Header("Authorization") token: String,
        @Path("itemId") itemId: Int,
        @Body request: UpdateItemRequest
    ): Response<ItemDto>

    @DELETE("api/v1/items/{itemId}")
    suspend fun deleteItem(
        @Header("Authorization") token: String,
        @Path("itemId") itemId: Int
    ): Response<SuccessResponse>
}
