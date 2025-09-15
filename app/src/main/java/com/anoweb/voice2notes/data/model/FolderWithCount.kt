package com.anoweb.voice2notes.data.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.anoweb.voice2notes.data.local.entity.FolderEntity


/**
 * Author: Mahmood Ahmad
 */


data class FolderWithCount(
    @Embedded val folder: FolderEntity,
    @ColumnInfo(name = "recording_count") val recordingCount: Int
)