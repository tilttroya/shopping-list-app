package com.shopping.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopping.app.data.repository.Result
import com.shopping.app.data.repository.ShoppingRepository
import com.shopping.app.data.repository.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AuthState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: ShoppingRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state

    fun register(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState(isLoading = true)
            when (val result = repository.register(email, password)) {
                is Result.Success -> {
                    tokenManager.saveToken(result.data.token, result.data.email)
                    _state.value = AuthState(isSuccess = true)
                }
                is Result.Error -> {
                    _state.value = AuthState(error = result.message)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState(isLoading = true)
            when (val result = repository.login(email, password)) {
                is Result.Success -> {
                    tokenManager.saveToken(result.data.token, result.data.email)
                    _state.value = AuthState(isSuccess = true)
                }
                is Result.Error -> {
                    _state.value = AuthState(error = result.message)
                }
            }
        }
    }

    fun checkAuth(onAuthenticated: () -> Unit, onNotAuthenticated: () -> Unit) {
        viewModelScope.launch {
            val token = tokenManager.token.first()
            if (!token.isNullOrEmpty()) onAuthenticated() else onNotAuthenticated()
        }
    }

    fun logout(onLogout: () -> Unit) {
        viewModelScope.launch {
            tokenManager.clearToken()
            withContext(Dispatchers.Main) {
                onLogout()
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
