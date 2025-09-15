package com.anoweb.voice2notes.domain.repository

import com.anoweb.voice2notes.data.local.entity.FolderEntity
import com.anoweb.voice2notes.data.model.DeletedFile
import com.anoweb.voice2notes.data.model.Folder
import com.anoweb.voice2notes.domain.model.AudioRecording
import kotlinx.coroutines.flow.Flow


/**
 * Author: Mahmood Ahmad
 */


interface AudioRecordingRepository {
    fun getAllRecordings(): Flow<List<AudioRecording>>
    suspend fun getRecordingById(id: Long): AudioRecording?
    fun getImportantRecordings(): Flow<List<AudioRecording>>
    suspend fun getRecordingsByDate(date: String): List<AudioRecording>
    suspend fun searchRecordings(query: String): List<AudioRecording>
    suspend fun saveRecording(recording: AudioRecording): Long
    suspend fun updateRecording(recording: AudioRecording)
    suspend fun deleteRecording(id: Long)
    suspend fun getRecordingsCount(): Int
    suspend fun getTotalFileSize(): Long
    suspend fun updateTranscriptionStatus(id: Long, status: String, confidence: Float)
    suspend fun updateTranscription(id: Long, transcription: String, status: String, confidence: Float)
    suspend fun updateNotes(id: Long, notes: String)
    suspend fun moveToTrash(id: Long)
    suspend fun restoreFromTrash(id: Long)
    suspend fun permanentlyDelete(id: Long)
    fun getAllDeletedFiles(): Flow<List<DeletedFile>>
    suspend fun getDeletedFileById(id: Long): DeletedFile?
    suspend fun cleanupOldDeletedFiles()

    fun getAllFolders(): Flow<List<Folder>>
    fun getAllFoldersWithCount(): Flow<List<Folder>>
    fun getRecordingsByFolder(folderId: Long): Flow<List<AudioRecording>>
    suspend fun createFolder(folder: FolderEntity): Long
    suspend fun updateFolder(folder: Folder)
    suspend fun deleteFolder(folderId: Long)
    suspend fun moveRecordingsToFolder(recordingIds: List<Long>, folderId: Long)
    suspend fun moveAllRecordingsFromFolderToFolder(fromFolderId: Long, toFolderId: Long)
    suspend fun getDefaultFolder(): FolderEntity?
    suspend fun createDefaultFolderIfNotExists()

}