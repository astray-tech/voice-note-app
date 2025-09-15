package com.anoweb.voice2notes.data.model


/**
 * Author: Mahmood Ahmad
 */


data class SignUpUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val errorMessage: String? = null,
    val isSignUpSuccessful: Boolean = false
)
