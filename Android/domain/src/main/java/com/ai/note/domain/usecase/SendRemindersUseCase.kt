package com.ai.note.domain.usecase

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.SendRemindersResult
import com.ai.note.domain.repository.TaskRepository
import com.github.michaelbull.result.Result
import javax.inject.Inject

/*
 * Created by DucHH on 23/11/25
 */

class SendRemindersUseCase @Inject constructor(
  private val taskRepository: TaskRepository,
) {
  suspend operator fun invoke(
    userId: String,
    taskIds: List<String>,
  ): Result<SendRemindersResult, AppError> =
    taskRepository.sendReminders(
      userId = userId,
      taskIds = taskIds,
    )
}

