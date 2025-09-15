package com.anoweb.voice2notes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anoweb.voice2notes.data.model.SignUpUiState
import com.anoweb.voice2notes.data.repositoryImpl.AuthRepositoryImpl
import com.anoweb.voice2notes.domain.repository.AuthRepository
import com.anoweb.voice2notes.domain.usecase.SignUpUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


/**
 * Author: Mahmood Ahmad
 */


class SignUpViewModel : ViewModel() {
    private val authRepository: AuthRepository = AuthRepositoryImpl()
    private val signUpUseCase = SignUpUseCase(authRepository)

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun signUp(email: String, password: String, name: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val result = signUpUseCase(email, password, name)

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                user = result.user,
                errorMessage = result.errorMessage,
                isSignUpSuccessful = result.user != null
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}