package com.anoweb.voice2notes.data.repositoryImpl

import android.util.Log
import com.anoweb.voice2notes.data.local.convertors.toEntity
import com.anoweb.voice2notes.data.local.convertors.toFolder
import com.anoweb.voice2notes.data.local.dao.AudioRecordingDao
import com.anoweb.voice2notes.data.local.dao.DeletedFileDao
import com.anoweb.voice2notes.data.local.dao.FolderDao
import com.anoweb.voice2notes.data.local.entity.AudioRecordingEntity
import com.anoweb.voice2notes.data.local.entity.DeletedFileEntity
import com.anoweb.voice2notes.data.local.entity.FolderEntity
import com.anoweb.voice2notes.data.model.DeletedFile
import com.anoweb.voice2notes.data.model.Folder
import com.anoweb.voice2notes.domain.mappers.toAudioRecording
import com.anoweb.voice2notes.domain.mappers.toDeletedFile
import com.anoweb.voice2notes.domain.mappers.toDomainModel
import com.anoweb.voice2notes.domain.mappers.toEntity
import com.anoweb.voice2notes.domain.model.AudioRecording
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


/**
 * Author: Mahmood Ahmad
 */


class AudioRecordingRepositoryImpl(
    private val dao: AudioRecordingDao,
    private val folderDao: FolderDao,
    private val deletedFileDao: DeletedFileDao
) : AudioRecordingRepository
{

    init {
        // Create default folder on first app launch
        CoroutineScope(Dispatchers.IO).launch {
            createDefaultFolderIfNotExists()
        }
    }

    override fun getAllRecordings(): Flow<List<AudioRecording>> {
        return dao.getAllRecordings().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getRecordingById(id: Long): AudioRecording? {
        return dao.getRecordingById(id)?.toDomainModel()
    }

    override fun getImportantRecordings(): Flow<List<AudioRecording>> {
        return dao.getImportantRecordings().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getRecordingsByDate(date: String): List<AudioRecording> {
        return dao.getRecordingsByDate(date).map { it.toDomainModel() }
    }

    override suspend fun searchRecordings(query: String): List<AudioRecording> {
        return dao.searchRecordings(query).map { it.toDomainModel() }
    }

    override suspend fun saveRecording(recording: AudioRecording): Long {
        return dao.insertRecording(recording.toEntity())
    }

    override suspend fun updateRecording(recording: AudioRecording) {
        dao.updateRecording(recording.toEntity())
    }

    override suspend fun deleteRecording(id: Long) {
        moveToTrash(id)
    }

    override suspend fun getRecordingsCount(): Int {
        return dao.getRecordingsCount()
    }

    override suspend fun getTotalFileSize(): Long {
        return dao.getTotalFileSize() ?: 0L
    }
    override suspend fun updateTranscriptionStatus(id: Long, status: String, confidence: Float) {
        dao.updateTranscription(id, "", status, confidence)
    }

    override suspend fun updateTranscription(id: Long, transcription: String, status: String, confidence: Float) {
        dao.updateTranscription(id, transcription, status, confidence)
    }

    override suspend fun updateNotes(id: Long, notes: String) {
        try {
            Log.d("AudioRecordingRepository", "Updating notes for recording $id")
            Log.d("AudioRecordingRepository", "Notes content: '$notes'")

            dao.updateRecordingNotes(id, notes)

            Log.d("AudioRecordingRepository", "Notes updated successfully")
        } catch (e: Exception) {
            Log.e("AudioRecordingRepository", "Failed to update recording notes", e)
            throw e
        }
    }




    override suspend fun moveToTrash(id: Long) {
        val recording = dao.getRecordingById(id)
        if (recording != null) {
            // Create deleted file entry
            val deletedFile = DeletedFileEntity(
                id = recording.id,
                originalTitle = recording.title,
                filePath = recording.filePath,
                duration = recording.duration,
                fileSize = recording.fileSize,
                createdAt = recording.createdAt,
                recordingDate = recording.recordingDate,
                recordingTime = recording.recordingTime,
                language = recording.language,
                quality = recording.quality,
                isImportant = recording.isImportant,
                notes = recording.notes,
                tags = recording.tags,
                transcription = recording.transcription,
                transcriptionStatus = recording.transcriptionStatus,
                transcriptionConfidence = recording.transcriptionConfidence,
                deletedAt = System.currentTimeMillis()
            )

            // Add to deleted files
            deletedFileDao.insertDeletedFile(deletedFile)

            // Remove from active recordings
            dao.deleteRecordingById(id)
        }
    }

    override suspend fun restoreFromTrash(id: Long) {
        val deletedFile = deletedFileDao.getDeletedFileById(id)
        if (deletedFile != null) {
            // Create recording entity from deleted file
            val recording = AudioRecordingEntity(
                id = deletedFile.id,
                title = deletedFile.originalTitle,
                filePath = deletedFile.filePath,
                duration = deletedFile.duration,
                fileSize = deletedFile.fileSize,
                createdAt = deletedFile.createdAt,
                recordingDate = deletedFile.recordingDate,
                recordingTime = deletedFile.recordingTime,
                language = deletedFile.language,
                quality = deletedFile.quality,
                isImportant = deletedFile.isImportant,
                notes = deletedFile.notes,
                tags = deletedFile.tags,
                transcription = deletedFile.transcription,
                transcriptionStatus = deletedFile.transcriptionStatus,
                transcriptionConfidence = deletedFile.transcriptionConfidence
            )

            // Add back to active recordings
            dao.insertRecording(recording)

            // Remove from deleted files
            deletedFileDao.permanentlyDeleteFileById(id)
        }
    }

    override suspend fun permanentlyDelete(id: Long) {
        val deletedFile = deletedFileDao.getDeletedFileById(id)
        if (deletedFile != null) {
            // Delete the actual file from storage
            try {
                val file = File(deletedFile.filePath)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                // Log error but continue with database deletion
            }

            // Remove from deleted files table
            deletedFileDao.permanentlyDeleteFileById(id)
        }
    }

    override fun getAllDeletedFiles(): Flow<List<DeletedFile>> {
        return deletedFileDao.getAllDeletedFiles().map { entities ->
            entities.map { it.toDeletedFile() }
        }
    }

    override suspend fun getDeletedFileById(id: Long): DeletedFile? {
        return deletedFileDao.getDeletedFileById(id)?.toDeletedFile()
    }

    override suspend fun cleanupOldDeletedFiles() {
        val thirtyDaysAgo = System.currentTimeMillis() - (30 * 24 * 60 * 60 * 1000L)
        deletedFileDao.deleteOldFiles(thirtyDaysAgo)
    }

    override fun getAllFolders(): Flow<List<Folder>> {
        return folderDao.getAllFolders().map { entities ->
            entities.map { it.toFolder() }
        }
    }

    override fun getAllFoldersWithCount(): Flow<List<Folder>> {
        return folderDao.getFoldersWithCount().map { foldersWithCount ->
            foldersWithCount.map { it.folder.toFolder(it.recordingCount) }
        }
    }

    override fun getRecordingsByFolder(folderId: Long): Flow<List<AudioRecording>> {
        return dao.getRecordingsByFolder(folderId).map { entities ->
            entities.map { it.toAudioRecording() }
        }
    }
    override suspend fun createFolder(folder: FolderEntity): Long {
        return folderDao.insertFolder(folder)
    }

    override suspend fun updateFolder(folder: Folder) {
        folderDao.updateFolder(folder.toEntity())
    }

    override suspend fun deleteFolder(folderId: Long) {
        folderDao.deleteFolderById(folderId)
    }

    override suspend fun moveRecordingsToFolder(recordingIds: List<Long>, folderId: Long) {
        dao.moveRecordingsToFolder(recordingIds, folderId)
    }

    override suspend fun moveAllRecordingsFromFolderToFolder(fromFolderId: Long, toFolderId: Long) {
        // Get all recordings from source folder and move them
        val recordings = dao.getRecordingsByFolder(fromFolderId).first()
        val recordingIds = recordings.map { it.id }
        if (recordingIds.isNotEmpty()) {
            dao.moveRecordingsToFolder(recordingIds, toFolderId)
        }
    }

    override suspend fun getDefaultFolder(): FolderEntity? {
        return folderDao.getDefaultFolder()
    }


    override suspend fun createDefaultFolderIfNotExists() {
        val existingDefault = folderDao.getDefaultFolder()
        if (existingDefault == null) {
            val currentTime = System.currentTimeMillis()
            val dateFormat = SimpleDateFormat("M/d/yyyy", Locale.getDefault())
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

            val defaultFolder = FolderEntity(
                name = "My Recordings",
                createdAt = currentTime,
                dateCreated = dateFormat.format(Date(currentTime)),
                timeCreated = timeFormat.format(Date(currentTime)),
                isDefault = true
            )

            folderDao.insertFolder(defaultFolder)
        }
    }

}
