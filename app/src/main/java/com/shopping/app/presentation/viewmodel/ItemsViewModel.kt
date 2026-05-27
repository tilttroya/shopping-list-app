package com.shopping.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopping.app.data.repository.Result
import com.shopping.app.data.repository.ShoppingRepository
import com.shopping.app.data.repository.TokenManager
import com.shopping.app.domain.model.Item
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ItemsState(
    val items: List<Item> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ItemsViewModel @Inject constructor(
    private val repository: ShoppingRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(ItemsState())
    val state: StateFlow<ItemsState> = _state

    fun loadItems(listId: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val token = tokenManager.token.first() ?: return@launch
            when (val result = repository.getItems(token, listId)) {
                is Result.Success -> _state.update { it.copy(items = result.data, isLoading = false) }
                is Result.Error -> _state.update { it.copy(error = result.message, isLoading = false) }
            }
        }
    }

    fun addItem(listId: Int, name: String, quantity: Double = 1.0, unit: String = "шт") {
        viewModelScope.launch {
            val token = tokenManager.token.first() ?: return@launch
            when (val result = repository.createItem(token, listId, name, quantity, unit)) {
                is Result.Success -> _state.update { it.copy(items = it.items + result.data) }
                is Result.Error -> _state.update { it.copy(error = result.message) }
            }
        }
    }

    fun toggleItem(itemId: Int, currentChecked: Boolean) {
        viewModelScope.launch {
            val token = tokenManager.token.first() ?: return@launch
            when (val result = repository.updateItem(token, itemId, !currentChecked)) {
                is Result.Success -> {
                    _state.update { state ->
                        state.copy(items = state.items.map {
                            if (it.id == itemId) result.data else it
                        })
                    }
                }
                is Result.Error -> _state.update { it.copy(error = result.message) }
            }
        }
    }

    fun deleteItem(itemId: Int) {
        viewModelScope.launch {
            val token = tokenManager.token.first() ?: return@launch
            when (val result = repository.deleteItem(token, itemId)) {
                is Result.Success -> {
                    _state.update { it.copy(items = it.items.filter { i -> i.id != itemId }) }
                }
                is Result.Error -> _state.update { it.copy(error = result.message) }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
