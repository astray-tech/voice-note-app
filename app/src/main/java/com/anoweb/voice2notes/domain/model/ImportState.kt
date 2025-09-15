package com.anoweb.voice2notes.domain.model

import java.util.UUID


/**
 * Author: Mahmood Ahmad
 */


data class ImportState(
    val isImporting: Boolean = false,
    val importProgress: Float = 0f,
    val importingFiles: List<ImportingFileInfo> = emptyList(),
    val error: String? = null,
    val completedImports: Int = 0,
    val totalImports: Int = 0
)

data class ImportingFileInfo(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val progress: Float = 0f,
    val isCompleted: Boolean = false,
    val recordingId: Long? = null
)