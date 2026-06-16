package com.ai.note.domain.usecase

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Task
import com.ai.note.domain.repository.TaskRepository
import com.github.michaelbull.result.Result
import javax.inject.Inject

/*
 * Created by DucHH on 23/11/25
 */

class UpdateTaskUseCase @Inject constructor(
  private val taskRepository: TaskRepository,
) {
  suspend operator fun invoke(
    userId: String,
    taskId: String,
    description: String? = null,
    priority: String? = null,
    assignee: String? = null,
  ): Result<Task, AppError> =
    taskRepository.updateTask(
      userId = userId,
      taskId = taskId,
      description = description,
      priority = priority,
      assignee = assignee,
    )
}

