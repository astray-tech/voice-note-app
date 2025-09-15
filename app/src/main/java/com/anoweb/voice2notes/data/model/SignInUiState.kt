package com.anoweb.voice2notes.data.model


/**
 * Author: Mahmood Ahmad
 */


data class SignInUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val errorMessage: String? = null,
    val isSignInSuccessful: Boolean = false
)