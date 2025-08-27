package com.example.marketapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketapp.data.User
import com.example.marketapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

// Состояния аутентификации
sealed class AuthUiState {
    object Initial : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // Состояние авторизации
    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Initial)
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    // Статус авторизации пользователя
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // Данные пользователя
    private val _userData = MutableStateFlow<UserData?>(null)
    val userData: StateFlow<UserData?> = _userData.asStateFlow()

    // Тестовые данные для авторизации
    private val validUsers = mapOf(
        "user@example.com" to "password123",
        "admin@example.com" to "admin123"
    )

    init {
        viewModelScope.launch {
            // Наблюдаем за состоянием аутентификации
            authRepository.observeAuthState().collectLatest { isAuthenticated ->
                _isLoggedIn.value = isAuthenticated
                if (isAuthenticated) {
                    val user = authRepository.getCurrentUser()
                    _userData.value = UserData(
                        id = "user_${user?.id ?: System.currentTimeMillis()}",
                        name = user?.name ?: "",
                        email = user?.email ?: "",
                        role = if (user?.isAdmin == true) "admin" else "user",
                        avatarUrl = user?.avatarUrl
                    )
                }
            }
        }
        // Проверяем состояние аутентификации при запуске
        checkAuthState()
    }
    
    private fun createTestUser() {
        _userData.value = UserData(
            id = "user_12345",
            name = "Иван Петров",
            email = "user@example.com",
            role = "user",
            avatarUrl = "https://randomuser.me/api/portraits/men/32.jpg"
        )
        _isLoggedIn.value = true
    }

    private fun checkAuthState() {
        viewModelScope.launch {
            val isLoggedIn = authRepository.isUserLoggedIn()
            _isLoggedIn.value = isLoggedIn
            if (isLoggedIn) {
                val user = authRepository.getCurrentUser()
                _userData.value = UserData(
                    id = "user_${user?.id ?: System.currentTimeMillis()}",
                    name = user?.name ?: "",
                    email = user?.email ?: "",
                    role = if (user?.isAdmin == true) "admin" else "user",
                    avatarUrl = user?.avatarUrl
                )
            }
        }
    }

    // Логин пользователя
    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthUiState.Loading
                
                val result = authRepository.login(email, password)
                result.fold(
                    onSuccess = { user ->
                        _userData.value = UserData(
                            id = "user_${user.id}",
                            name = user.name,
                            email = user.email,
                            role = if (user.isAdmin) "admin" else "user",
                            avatarUrl = user.avatarUrl
                        )
                        _isLoggedIn.value = true
                        _authState.value = AuthUiState.Success
                        Log.d("AuthViewModel", "Login successful for: ${user.email}")
                    },
                    onFailure = { e ->
                        Log.e("AuthViewModel", "Login failed: ${e.message}")
                        _authState.value = AuthUiState.Error(e.message ?: "Неизвестная ошибка при входе")
                    }
                )
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Login error", e)
                _authState.value = AuthUiState.Error("Произошла ошибка при авторизации: ${e.message}")
            }
        }
    }
    
    // Регистрация пользователя
    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthUiState.Loading
                
                val result = authRepository.register(name, email, password)
                result.fold(
                    onSuccess = { user ->
                        _userData.value = UserData(
                            id = "user_${user.id}",
                            name = user.name,
                            email = user.email,
                            role = if (user.isAdmin) "admin" else "user",
                            avatarUrl = user.avatarUrl
                        )
                        _isLoggedIn.value = true
                        _authState.value = AuthUiState.Success
                        Log.d("AuthViewModel", "Registration successful for: ${user.email}")
                    },
                    onFailure = { e ->
                        Log.e("AuthViewModel", "Registration failed: ${e.message}")
                        _authState.value = AuthUiState.Error(e.message ?: "Неизвестная ошибка при регистрации")
                    }
                )
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Registration error", e)
                _authState.value = AuthUiState.Error("Произошла ошибка при регистрации: ${e.message}")
            }
        }
    }
    
    // Выход из системы
    fun logout() {
        viewModelScope.launch {
            try {
                // Вызываем метод logout в репозитории
                authRepository.logout()
                
                // Обновляем локальное состояние
                _userData.value = null
                _isLoggedIn.value = false
                _authState.value = AuthUiState.Initial
                
                Log.d("AuthViewModel", "User logged out")
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Logout error", e)
                _authState.value = AuthUiState.Error("Ошибка при выходе из системы: ${e.message}")
            }
        }
    }

    fun updateProfile(user: User) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            try {
                val result = authRepository.updateUserProfile(user)
                result.fold(
                    onSuccess = { updatedUser ->
                        _authState.value = AuthUiState.Success
                        _userData.value = UserData(
                            id = "user_${updatedUser.id}",
                            name = updatedUser.name,
                            email = updatedUser.email,
                            role = if (updatedUser.isAdmin) "admin" else "user",
                            avatarUrl = updatedUser.avatarUrl
                        )
                    },
                    onFailure = { error ->
                        _authState.value = AuthUiState.Error(error.message ?: "Ошибка при обновлении профиля")
                    }
                )
            } catch (e: Exception) {
                _authState.value = AuthUiState.Error(e.message ?: "Неизвестная ошибка")
            }
        }
    }

    fun clearAuthState() {
        _authState.value = AuthUiState.Initial
    }
}

// Модель данных пользователя
data class UserData(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "user",
    val avatarUrl: String? = null
)

// Расширение для String для capitalize
fun String.capitalize(): String {
    return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
} 