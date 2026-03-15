package com.example.facefit.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.facefit.domain.models.AuthState
import com.example.facefit.domain.repositories.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)


class AuthViewModel (
    private val authRepository: AuthRepository) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthState.Loading)

    private var _uiState = kotlinx.coroutines.flow.MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = authRepository.signIn(email, password)
            _uiState.value = if (result.isFailure) {
                AuthUiState(errorMessage = result.exceptionOrNull()?.message ?: "Sign-in failed")
            } else {
                AuthUiState()
            }
        }
    }

    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = authRepository.signUp(email, password, displayName)
            _uiState.value = if (result.isFailure) {
                AuthUiState(errorMessage = result.exceptionOrNull()?.message ?: "Sign-up failed")
            } else {
                AuthUiState()
            }
        }
    }

    fun signOut() = authRepository.signOut()

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
