package com.aitrade.app.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aitrade.app.domain.model.User
import com.aitrade.app.domain.repository.AuthRepository
import com.aitrade.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val user: User? = null,
    val isLoggedIn: Boolean = false,
)

data class LoginFormState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
)

data class RegisterFormState(
    val email: String = "",
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val emailError: String? = null,
    val usernameError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _loginForm = MutableStateFlow(LoginFormState())
    val loginForm: StateFlow<LoginFormState> = _loginForm.asStateFlow()

    private val _registerForm = MutableStateFlow(RegisterFormState())
    val registerForm: StateFlow<RegisterFormState> = _registerForm.asStateFlow()

    init {
        checkSavedSession()
    }

    private fun checkSavedSession() {
        viewModelScope.launch {
            val user = authRepository.getSavedUser()
            val tokens = authRepository.getSavedTokens()
            if (user != null && tokens != null) {
                _uiState.value = _uiState.value.copy(user = user, isLoggedIn = true)
            }
        }
    }

    fun updateLoginEmail(email: String) {
        _loginForm.value = _loginForm.value.copy(
            email = email,
            emailError = null,
        )
    }

    fun updateLoginPassword(password: String) {
        _loginForm.value = _loginForm.value.copy(
            password = password,
            passwordError = null,
        )
    }

    fun login() {
        val form = _loginForm.value
        val emailError = if (form.email.isBlank()) "Email is required" else null
        val passwordError = if (form.password.isBlank()) "Password is required" else null

        if (emailError != null || passwordError != null) {
            _loginForm.value = form.copy(emailError = emailError, passwordError = passwordError)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = authRepository.login(form.email, form.password)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        user = result.data.first,
                        isLoggedIn = true,
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message,
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun updateRegisterEmail(email: String) {
        _registerForm.value = _registerForm.value.copy(email = email, emailError = null)
    }

    fun updateRegisterUsername(username: String) {
        _registerForm.value = _registerForm.value.copy(username = username, usernameError = null)
    }

    fun updateRegisterPassword(password: String) {
        _registerForm.value = _registerForm.value.copy(password = password, passwordError = null)
    }

    fun updateRegisterConfirmPassword(password: String) {
        _registerForm.value = _registerForm.value.copy(
            confirmPassword = password,
            confirmPasswordError = null,
        )
    }

    fun register() {
        val form = _registerForm.value
        val emailError = if (form.email.isBlank()) "Email is required"
            else if (!form.email.contains("@")) "Invalid email" else null
        val usernameError = if (form.username.isBlank()) "Username is required"
            else if (form.username.length < 3) "At least 3 characters" else null
        val passwordError = if (form.password.isBlank()) "Password is required"
            else if (form.password.length < 8) "At least 8 characters" else null
        val confirmError = if (form.confirmPassword != form.password) "Passwords do not match" else null

        if (emailError != null || usernameError != null || passwordError != null || confirmError != null) {
            _registerForm.value = form.copy(
                emailError = emailError,
                usernameError = usernameError,
                passwordError = passwordError,
                confirmPasswordError = confirmError,
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = authRepository.register(form.email, form.username, form.password)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        user = result.data.first,
                        isLoggedIn = true,
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message,
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.clearSession()
            _uiState.value = AuthUiState()
        }
    }
}
