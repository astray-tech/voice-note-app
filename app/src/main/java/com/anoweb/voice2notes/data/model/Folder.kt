package com.anoweb.voice2notes.data.model


/**
 * Author: Mahmood Ahmad
 */


data class Folder(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val dateCreated: String,
    val timeCreated: String,
    val isDefault: Boolean = false,
    val recordingCount: Int = 0
)