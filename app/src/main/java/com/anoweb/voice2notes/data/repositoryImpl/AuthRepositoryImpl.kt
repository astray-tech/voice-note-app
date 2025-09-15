package com.anoweb.voice2notes.data.repositoryImpl

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import com.anoweb.voice2notes.data.model.AuthResult
import com.anoweb.voice2notes.data.model.User
import com.anoweb.voice2notes.domain.repository.AuthRepository
import kotlinx.coroutines.tasks.await


/**
 * Author: Mahmood Ahmad
 */


class AuthRepositoryImpl : AuthRepository {
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun signUp(email: String, password: String, name: String): AuthResult {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user

            if (firebaseUser != null) {
                val user = User(
                    uid = firebaseUser.uid,
                    name = name,
                    email = email
                )

                // Save user data to Firestore
                firestore.collection("users")
                    .document(firebaseUser.uid)
                    .set(user)
                    .await()

                AuthResult(user = user)
            } else {
                AuthResult(errorMessage = "Failed to create user")
            }
        } catch (e: Exception) {
            AuthResult(errorMessage = e.message ?: "Unknown error occurred")
        }
    }

    override suspend fun signIn(email: String, password: String): AuthResult {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user

            if (firebaseUser != null) {
                val userDoc = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .get()
                    .await()

                val user = userDoc.toObject<User>()
                AuthResult(user = user)
            } else {
                AuthResult(errorMessage = "Failed to sign in")
            }
        } catch (e: Exception) {
            AuthResult(errorMessage = e.message ?: "Unknown error occurred")
        }
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }

    override suspend fun getCurrentUser(): User? {
        val firebaseUser = firebaseAuth.currentUser
        return if (firebaseUser != null) {
            try {
                val userDoc = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .get()
                    .await()
                userDoc.toObject<User>()
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }
}
