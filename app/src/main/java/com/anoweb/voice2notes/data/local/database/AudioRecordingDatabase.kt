package com.anoweb.voice2notes.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.anoweb.voice2notes.data.local.convertors.Converters
import com.anoweb.voice2notes.data.local.dao.AudioRecordingDao
import com.anoweb.voice2notes.data.local.dao.DeletedFileDao
import com.anoweb.voice2notes.data.local.dao.FolderDao
import com.anoweb.voice2notes.data.local.dao.TemplateDao
import com.anoweb.voice2notes.data.local.entity.AudioRecordingEntity
import com.anoweb.voice2notes.data.local.entity.DeletedFileEntity
import com.anoweb.voice2notes.data.local.entity.FolderEntity
import com.anoweb.voice2notes.data.local.entity.Template


/**
 * Author: Mahmood Ahmad
 */


@Database(
    entities = [AudioRecordingEntity::class, DeletedFileEntity::class, Template::class, FolderEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AudioRecordingDatabase : RoomDatabase() {
    abstract fun audioRecordingDao(): AudioRecordingDao
    abstract fun deletedFileDao(): DeletedFileDao
    abstract fun templateDao(): TemplateDao
    abstract fun folderDao(): FolderDao

    companion object {
        @Volatile
        private var INSTANCE: AudioRecordingDatabase? = null

        fun getDatabase(context: Context): AudioRecordingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AudioRecordingDatabase::class.java,
                    "audio_recording_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}