package com.anoweb.voice2notes.domain.repository

import com.anoweb.voice2notes.data.model.AuthResult
import com.anoweb.voice2notes.data.model.User


/**
 * Author: Mahmood Ahmad
 */


interface AuthRepository {
    suspend fun signUp(email: String, password: String, name: String): AuthResult
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun signOut()
    suspend fun getCurrentUser(): User?
}