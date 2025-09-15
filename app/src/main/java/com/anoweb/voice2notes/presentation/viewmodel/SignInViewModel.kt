package com.anoweb.voice2notes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anoweb.voice2notes.data.model.SignInUiState
import com.anoweb.voice2notes.data.repositoryImpl.AuthRepositoryImpl
import com.anoweb.voice2notes.domain.repository.AuthRepository
import com.anoweb.voice2notes.domain.usecase.SignInUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Author: Mahmood Ahmad
 */


class SignInViewModel : ViewModel() {
    private val authRepository: AuthRepository = AuthRepositoryImpl()
    private val signInUseCase = SignInUseCase(authRepository)

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val result = signInUseCase(email, password)

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                user = result.user,
                errorMessage = result.errorMessage,
                isSignInSuccessful = result.user != null
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}