package com.anoweb.voice2notes.data.model


/**
 * Author: Mahmood Ahmad
 */


data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
