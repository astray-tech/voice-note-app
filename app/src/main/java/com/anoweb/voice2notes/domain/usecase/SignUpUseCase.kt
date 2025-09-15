package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.data.model.AuthResult
import com.anoweb.voice2notes.domain.repository.AuthRepository


/**
 * Author: Mahmood Ahmad
 */


class SignUpUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String, name: String): AuthResult {
        // Add validation logic here
        if (email.isBlank() || password.isBlank() || name.isBlank()) {
            return AuthResult(errorMessage = "All fields are required")
        }

        if (!isValidEmail(email)) {
            return AuthResult(errorMessage = "Invalid email format")
        }

        if (password.length < 6) {
            return AuthResult(errorMessage = "Password must be at least 6 characters")
        }

        return authRepository.signUp(email, password, name)
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}