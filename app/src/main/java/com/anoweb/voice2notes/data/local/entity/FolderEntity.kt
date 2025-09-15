package com.anoweb.voice2notes.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Author: Mahmood Ahmad
 */


@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "date_created")
    val dateCreated: String,

    @ColumnInfo(name = "time_created")
    val timeCreated: String,

    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false
)