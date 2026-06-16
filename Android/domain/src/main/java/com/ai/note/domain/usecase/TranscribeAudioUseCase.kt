package com.ai.note.domain.usecase

import com.ai.note.domain.model.AppError
import com.ai.note.domain.repository.MeetingRepository
import com.github.michaelbull.result.Result
import java.io.File
import javax.inject.Inject

/*
 * Created by AI Assistant on 23/11/25
 */
class TranscribeAudioUseCase @Inject constructor(
  private val meetingRepository: MeetingRepository,
) {
  suspend operator fun invoke(
    meetingId: String,
    audioFile: File,
  ): Result<String, AppError> {
    return meetingRepository.transcribeAudio(meetingId, audioFile)
  }
}
