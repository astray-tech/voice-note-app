package com.anoweb.voice2notes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.anoweb.voice2notes.data.local.entity.DeletedFileEntity
import kotlinx.coroutines.flow.Flow


/**
 * Author: Mahmood Ahmad
 */


@Dao
interface DeletedFileDao {
    @Query("SELECT * FROM deleted_files ORDER BY deleted_at DESC")
    fun getAllDeletedFiles(): Flow<List<DeletedFileEntity>>

    @Query("SELECT * FROM deleted_files WHERE id = :id")
    suspend fun getDeletedFileById(id: Long): DeletedFileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeletedFile(deletedFile: DeletedFileEntity)

    @Delete
    suspend fun permanentlyDeleteFile(deletedFile: DeletedFileEntity)

    @Query("DELETE FROM deleted_files WHERE id = :id")
    suspend fun permanentlyDeleteFileById(id: Long)

    @Query("DELETE FROM deleted_files WHERE deleted_at < :timestamp")
    suspend fun deleteOldFiles(timestamp: Long)

    @Query("SELECT COUNT(*) FROM deleted_files")
    suspend fun getDeletedFilesCount(): Int
}