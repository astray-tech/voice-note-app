package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.data.model.DeletedFile
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Author: Mahmood Ahmad
 */


@Singleton
class GetDeletedFilesUseCase @Inject constructor(
    private val repository: AudioRecordingRepository
) {
    operator fun invoke(): Flow<List<DeletedFile>> {
        return repository.getAllDeletedFiles()
    }
}