package com.ai.note.domain.usecase

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Task
import com.ai.note.domain.repository.TaskRepository
import com.github.michaelbull.result.Result
import javax.inject.Inject

/*
 * Created by DucHH on 21/11/25
 */
class CompleteTaskUseCase @Inject constructor(
  private val taskRepository: TaskRepository,
) {
  suspend operator fun invoke(
    userId: String,
    taskId: String,
    status: String,
  ): Result<Task, AppError> =
    taskRepository.completeTask(
      userId = userId,
      taskId = taskId,
      status = status,
    )
}

