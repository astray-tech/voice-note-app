package com.anoweb.voice2notes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.anoweb.voice2notes.data.local.entity.AudioRecordingEntity
import kotlinx.coroutines.flow.Flow


/**
 * Author: Mahmood Ahmad
 */


@Dao
interface AudioRecordingDao {
    @Query("SELECT * FROM audio_recordings WHERE folder_id = :folderId ORDER BY created_at DESC")
    fun getRecordingsByFolder(folderId: Long): Flow<List<AudioRecordingEntity>>

    @Query("SELECT * FROM audio_recordings ORDER BY created_at DESC")
    fun getAllRecordings(): Flow<List<AudioRecordingEntity>>

    @Query("SELECT * FROM audio_recordings WHERE id = :id")
    suspend fun getRecordingById(id: Long): AudioRecordingEntity?

    @Query("SELECT * FROM audio_recordings WHERE is_important = 1 ORDER BY created_at DESC")
    fun getImportantRecordings(): Flow<List<AudioRecordingEntity>>

    @Query("SELECT * FROM audio_recordings WHERE transcription_status = :status ORDER BY created_at DESC")
    suspend fun getRecordingsByTranscriptionStatus(status: String): List<AudioRecordingEntity>

    @Query("SELECT * FROM audio_recordings WHERE recording_date = :date ORDER BY created_at DESC")
    suspend fun getRecordingsByDate(date: String): List<AudioRecordingEntity>

    @Query("SELECT * FROM audio_recordings WHERE title LIKE '%' || :query || '%' ORDER BY created_at DESC")
    suspend fun searchRecordings(query: String): List<AudioRecordingEntity>

    @Insert
    suspend fun insertRecording(recording: AudioRecordingEntity): Long

    @Update
    suspend fun updateRecording(recording: AudioRecordingEntity)

    @Query("UPDATE audio_recordings SET folder_id = :folderId WHERE id IN (:recordingIds)")
    suspend fun moveRecordingsToFolder(recordingIds: List<Long>, folderId: Long)

    @Query("UPDATE audio_recordings SET transcription = :transcription, transcription_status = :status, transcription_confidence = :confidence WHERE id = :id")
    suspend fun updateTranscription(id: Long, transcription: String, status: String, confidence: Float)

    @Query("UPDATE audio_recordings SET notes = :notes WHERE id = :id")
    suspend fun updateNotes(id: Long, notes: String)

    @Delete
    suspend fun deleteRecording(recording: AudioRecordingEntity)

    @Query("DELETE FROM audio_recordings WHERE id = :id")
    suspend fun deleteRecordingById(id: Long)

    @Query("SELECT COUNT(*) FROM audio_recordings")
    suspend fun getRecordingsCount(): Int

    @Query("SELECT COUNT(*) FROM audio_recordings WHERE folder_id = :folderId")
    suspend fun getRecordingsCountByFolder(folderId: Long): Int

    @Query("SELECT SUM(file_size) FROM audio_recordings")
    suspend fun getTotalFileSize(): Long?

    @Query("UPDATE audio_recordings SET notes = :notes WHERE id = :recordingId")
    suspend fun updateRecordingNotes(recordingId: Long, notes: String)
    @Query("SELECT * FROM audio_recordings ORDER BY created_at DESC")
    fun getAllRecordingsDesc(): Flow<List<AudioRecordingEntity>>

    @Query("SELECT * FROM audio_recordings ORDER BY created_at ASC")
    fun getAllRecordingsAsc(): Flow<List<AudioRecordingEntity>>

}