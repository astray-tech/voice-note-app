package com.anoweb.voice2notes.di

import android.content.Context
import com.anoweb.voice2notes.domain.utils.FileStorageHelper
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
object AppModule {

    @Provides
    fun provideWhisperManager(@ApplicationContext context: Context): WhisperManager {
        return WhisperManager(context)
    }
    @Module
    @InstallIn(SingletonComponent::class)
    object FileStorageModule {

        @Provides
        @Singleton
        fun provideFileStorageHelper(@ApplicationContext context: Context): FileStorageHelper {
            return FileStorageHelper(context)
        }
    }
}
