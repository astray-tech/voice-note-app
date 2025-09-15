package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.data.model.AuthResult
import com.anoweb.voice2notes.domain.repository.AuthRepository


/**
 * Author: Mahmood Ahmad
 */


class SignInUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AuthResult {
        if (email.isBlank() || password.isBlank()) {
            return AuthResult(errorMessage = "Email and password are required")
        }

        return authRepository.signIn(email, password)
    }
}