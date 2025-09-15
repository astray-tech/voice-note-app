package com.anoweb.voice2notes.di

import android.content.Context
import com.anoweb.voice2notes.data.local.dao.TemplateDao
import com.anoweb.voice2notes.domain.repository.TemplateRepository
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
object ModelModule {

    @Provides
    @Singleton
    fun provideTemplateRepository(
        templateDao: TemplateDao
    ): TemplateRepository {
        return TemplateRepository(templateDao)
    }
    @Provides
    fun provideContext(@ApplicationContext context: Context): Context = context
}