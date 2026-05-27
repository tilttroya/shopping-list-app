package com.shopping.app.data.repository

import com.shopping.app.data.remote.api.ApiService
import com.shopping.app.data.remote.dto.*
import com.shopping.app.domain.model.Item
import com.shopping.app.domain.model.ShoppingList
import com.shopping.app.domain.model.User
import javax.inject.Inject
import javax.inject.Singleton

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}

@Singleton
class ShoppingRepository @Inject constructor(
    private val api: ApiService
) {
    // ── Auth ──────────────────────────────────────────────
    suspend fun register(email: String, password: String): Result<User> {
        return try {
            val response = api.register(RegisterRequest(email, password))
            if (response.isSuccessful) {
                val body = response.body()!!
                Result.Success(User(body.token, body.userId, body.email))
            } else {
                Result.Error("Ошибка регистрации: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером")
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val body = response.body()!!
                Result.Success(User(body.token, body.userId, body.email))
            } else {
                Result.Error("Неверный email или пароль")
            }
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером")
        }
    }

    // ── Lists ─────────────────────────────────────────────
    suspend fun getLists(token: String): Result<List<ShoppingList>> {
        return try {
            val response = api.getLists("Bearer $token")
            if (response.isSuccessful) {
                Result.Success(response.body()!!.map { it.toDomain() })
            } else {
                Result.Error("Ошибка загрузки списков")
            }
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером")
        }
    }

    suspend fun searchLists(token: String, query: String): Result<List<ShoppingList>> {
        return try {
            val response = api.searchLists("Bearer $token", query)
            if (response.isSuccessful) {
                Result.Success(response.body()!!.map { it.toDomain() })
            } else {
                Result.Error("Ошибка поиска")
            }
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером")
        }
    }

    suspend fun createList(token: String, name: String): Result<ShoppingList> {
        return try {
            val response = api.createList("Bearer $token", CreateListRequest(name))
            if (response.isSuccessful) {
                Result.Success(response.body()!!.toDomain())
            } else {
                Result.Error("Ошибка создания списка")
            }
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером")
        }
    }

    suspend fun deleteList(token: String, listId: Int): Result<Unit> {
        return try {
            val response = api.deleteList("Bearer $token", listId)
            if (response.isSuccessful) Result.Success(Unit)
            else Result.Error("Ошибка удаления списка")
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером")
        }
    }

    // ── Items ─────────────────────────────────────────────
    suspend fun getItems(token: String, listId: Int): Result<List<Item>> {
        return try {
            val response = api.getItems("Bearer $token", listId)
            if (response.isSuccessful) {
                Result.Success(response.body()!!.map { it.toDomain() })
            } else {
                Result.Error("Ошибка загрузки товаров")
            }
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером")
        }
    }

    suspend fun createItem(token: String, listId: Int, name: String, quantity: Double, unit: String): Result<Item> {
        return try {
            val response = api.createItem("Bearer $token", listId, CreateItemRequest(name, quantity, unit))
            if (response.isSuccessful) {
                Result.Success(response.body()!!.toDomain())
            } else {
                Result.Error("Ошибка добавления товара")
            }
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером")
        }
    }

    suspend fun updateItem(token: String, itemId: Int, isChecked: Boolean): Result<Item> {
        return try {
            val response = api.updateItem("Bearer $token", itemId, UpdateItemRequest(isChecked = isChecked))
            if (response.isSuccessful) {
                Result.Success(response.body()!!.toDomain())
            } else {
                Result.Error("Ошибка обновления товара")
            }
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером")
        }
    }

    suspend fun deleteItem(token: String, itemId: Int): Result<Unit> {
        return try {
            val response = api.deleteItem("Bearer $token", itemId)
            if (response.isSuccessful) Result.Success(Unit)
            else Result.Error("Ошибка удаления товара")
        } catch (e: Exception) {
            Result.Error("Нет соединения с сервером")
        }
    }

    // ── Mappers ───────────────────────────────────────────
    private fun ShoppingListDto.toDomain() = ShoppingList(id, name, createdAt, itemCount)
    private fun ItemDto.toDomain() = Item(id, listId, name, quantity, unit, isChecked, createdAt)
}
