package com.shopping.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopping.app.data.repository.Result
import com.shopping.app.data.repository.ShoppingRepository
import com.shopping.app.data.repository.TokenManager
import com.shopping.app.domain.model.ShoppingList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListsState(
    val lists: List<ShoppingList> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val searchHistory: List<String> = emptyList(),
    val isSearchActive: Boolean = false
)

@HiltViewModel
class ListsViewModel @Inject constructor(
    private val repository: ShoppingRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(ListsState())
    val state: StateFlow<ListsState> = _state

    private val _searchQuery = MutableStateFlow("")

    init {
        loadLists()
        observeSearch()
    }

    @OptIn(FlowPreview::class)
    private fun observeSearch() {
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isBlank()) {
                        loadLists()
                    } else {
                        searchLists(query)
                    }
                }
        }
    }

    fun loadLists() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val token = tokenManager.token.first() ?: return@launch
            when (val result = repository.getLists(token)) {
                is Result.Success -> _state.update { it.copy(lists = result.data, isLoading = false) }
                is Result.Error -> _state.update { it.copy(error = result.message, isLoading = false) }
            }
        }
    }

    private fun searchLists(query: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val token = tokenManager.token.first() ?: return@launch
            when (val result = repository.searchLists(token, query)) {
                is Result.Success -> _state.update { it.copy(lists = result.data, isLoading = false) }
                is Result.Error -> _state.update { it.copy(error = result.message, isLoading = false) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _state.update { it.copy(searchQuery = query) }
        _searchQuery.value = query
    }

    fun onSearchSubmit(query: String) {
        if (query.isBlank()) return
        val history = (_state.value.searchHistory.filter { it != query } + query)
            .takeLast(10)
            .reversed()
        _state.update { it.copy(searchHistory = history) }
        addToHistory(query)
    }

    private fun addToHistory(query: String) {
        val current = _state.value.searchHistory.toMutableList()
        current.remove(query)
        current.add(0, query)
        if (current.size > 10) current.removeLast()
        _state.update { it.copy(searchHistory = current) }
    }

    fun clearSearch() {
        _state.update { it.copy(searchQuery = "") }
        _searchQuery.value = ""
        loadLists()
    }

    fun clearHistory() {
        _state.update { it.copy(searchHistory = emptyList()) }
    }

    fun setSearchActive(active: Boolean) {
        _state.update { it.copy(isSearchActive = active) }
    }

    fun createList(name: String) {
        viewModelScope.launch {
            val token = tokenManager.token.first() ?: return@launch
            when (val result = repository.createList(token, name)) {
                is Result.Success -> {
                    _state.update { it.copy(lists = listOf(result.data) + it.lists) }
                }
                is Result.Error -> _state.update { it.copy(error = result.message) }
            }
        }
    }

    fun deleteList(listId: Int) {
        viewModelScope.launch {
            val token = tokenManager.token.first() ?: return@launch
            when (repository.deleteList(token, listId)) {
                is Result.Success -> {
                    _state.update { it.copy(lists = it.lists.filter { l -> l.id != listId }) }
                }
                is Result.Error -> loadLists()
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
