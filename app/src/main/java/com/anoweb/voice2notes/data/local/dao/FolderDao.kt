package com.anoweb.voice2notes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.anoweb.voice2notes.data.local.entity.FolderEntity
import com.anoweb.voice2notes.data.model.FolderWithCount
import kotlinx.coroutines.flow.Flow

/**
 * Author: Mahmood Ahmad
 */


@Dao
interface FolderDao {
    @Query("SELECT * FROM folders ORDER BY is_default DESC, created_at DESC")
    fun getAllFolders(): Flow<List<FolderEntity>>

    @Query("SELECT f.*, COUNT(ar.id) as recording_count FROM folders f LEFT JOIN audio_recordings ar ON f.id = ar.folder_id GROUP BY f.id ORDER BY f.is_default DESC, f.created_at DESC")
    fun getFoldersWithCount(): Flow<List<FolderWithCount>>

    @Query("SELECT * FROM folders WHERE id = :id")
    suspend fun getFolderById(id: Long): FolderEntity?

    @Query("SELECT * FROM folders WHERE is_default = 1 LIMIT 1")
    suspend fun getDefaultFolder(): FolderEntity?

    @Insert
    suspend fun insertFolder(folder: FolderEntity): Long

    @Update
    suspend fun updateFolder(folder: FolderEntity)

    @Delete
    suspend fun deleteFolder(folder: FolderEntity)

    @Query("DELETE FROM folders WHERE id = :id AND is_default = 0")
    suspend fun deleteFolderById(id: Long)

    @Query("SELECT COUNT(*) FROM folders")
    suspend fun getFoldersCount(): Int
}
