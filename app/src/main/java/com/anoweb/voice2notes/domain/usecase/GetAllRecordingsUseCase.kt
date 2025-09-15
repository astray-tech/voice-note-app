package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.domain.model.AudioRecording
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import kotlinx.coroutines.flow.Flow


/**
 * Author: Mahmood Ahmad
 */


class GetAllRecordingsUseCase(
    private val repository: AudioRecordingRepository
) {
    operator fun invoke(): Flow<List<AudioRecording>> {
        return repository.getAllRecordings()
    }
}