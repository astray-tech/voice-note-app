package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.data.model.Folder
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
/**
 * Author: Mahmood Ahmad
 */


@Singleton
class GetAllFoldersUseCase @Inject constructor(
    private val repository: AudioRecordingRepository
) {
    operator fun invoke(): Flow<List<Folder>> {
        return repository.getAllFoldersWithCount()
    }
}