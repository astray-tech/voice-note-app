package com.anoweb.voice2notes.di

import android.content.Context
import com.anoweb.voice2notes.data.local.dao.AudioRecordingDao
import com.anoweb.voice2notes.data.local.dao.DeletedFileDao
import com.anoweb.voice2notes.data.local.dao.FolderDao
import com.anoweb.voice2notes.data.local.dao.TemplateDao
import com.anoweb.voice2notes.data.local.database.AudioRecordingDatabase
import com.anoweb.voice2notes.data.repositoryImpl.AudioRecordingRepositoryImpl
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import com.anoweb.voice2notes.domain.usecase.DeleteRecordingUseCase
import com.anoweb.voice2notes.domain.usecase.ExportRecordingUseCase
import com.anoweb.voice2notes.domain.usecase.GetAllRecordingsUseCase
import com.anoweb.voice2notes.domain.usecase.GetDeletedFilesUseCase
import com.anoweb.voice2notes.domain.usecase.MoveToTrashUseCase
import com.anoweb.voice2notes.domain.usecase.PermanentlyDeleteUseCase
import com.anoweb.voice2notes.domain.usecase.RestoreFromTrashUseCase
import com.anoweb.voice2notes.domain.usecase.SaveRecordingUseCase
import com.anoweb.voice2notes.domain.usecase.TranscribeAudioUseCase
import com.anoweb.voice2notes.whisper.WhisperManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


/**
 * Author: Mahmood Ahmad
 */


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAudioRecordingDatabase(@ApplicationContext context: Context): AudioRecordingDatabase {
        return AudioRecordingDatabase.getDatabase(context)
    }

    @Provides
    fun provideAudioRecordingDao(database: AudioRecordingDatabase): AudioRecordingDao {
        return database.audioRecordingDao()
    }

    // Add this missing provider method for DeletedFileDao
    @Provides
    fun provideDeletedFileDao(database: AudioRecordingDatabase): DeletedFileDao {
        return database.deletedFileDao()
    }
    @Provides
    fun provideFolderDao(database: AudioRecordingDatabase): FolderDao {
        return database.folderDao()
    }
    @Provides
    @Singleton
    fun provideAudioRecordingRepository(
        dao: AudioRecordingDao,
        deletedFileDao: DeletedFileDao,
        folderDao: FolderDao
    ): AudioRecordingRepository {
        return AudioRecordingRepositoryImpl(
            dao,
            deletedFileDao = deletedFileDao,
            folderDao = folderDao
        )
    }

    @Provides
    fun provideSaveRecordingUseCase(repository: AudioRecordingRepository): SaveRecordingUseCase {
        return SaveRecordingUseCase(repository)
    }

    @Provides
    fun provideGetAllRecordingsUseCase(repository: AudioRecordingRepository): GetAllRecordingsUseCase {
        return GetAllRecordingsUseCase(repository)
    }

    @Provides
    fun provideDeleteRecordingUseCase(repository: AudioRecordingRepository): DeleteRecordingUseCase {
        return DeleteRecordingUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideTranscriptionAudioUsecae(
        repository: AudioRecordingRepository,
        whisperManager: WhisperManager
    ): TranscribeAudioUseCase {
        return TranscribeAudioUseCase(repository = repository, whisperManager = whisperManager)
    }

    @Provides
    @Singleton
    fun provideExportRecordingUseCase(
        @ApplicationContext context: Context,
        repository: AudioRecordingRepository
    ): ExportRecordingUseCase {
        return ExportRecordingUseCase(context, repository)
    }

    @Provides
    @Singleton
    fun provideMoveToTrashUseCase(
        repository: AudioRecordingRepository
    ): MoveToTrashUseCase {
        return MoveToTrashUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideRestoreFromTrashUseCase(
        repository: AudioRecordingRepository
    ): RestoreFromTrashUseCase {
        return RestoreFromTrashUseCase(repository)
    }

    @Provides
    @Singleton
    fun providePermanentlyDeleteUseCase(
        repository: AudioRecordingRepository
    ): PermanentlyDeleteUseCase {
        return PermanentlyDeleteUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetDeletedFileUseCase(
        repository: AudioRecordingRepository
    ): GetDeletedFilesUseCase {
        return GetDeletedFilesUseCase(repository)
    }
    @Provides
    fun provideTemplateDao(db: AudioRecordingDatabase): TemplateDao =
        db.templateDao()
}

