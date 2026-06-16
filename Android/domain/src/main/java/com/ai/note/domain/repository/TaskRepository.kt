package com.ai.note.domain.repository

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.SendRemindersResult
import com.ai.note.domain.model.Task
import com.ai.note.domain.model.TaskList
import com.github.michaelbull.result.Result

/*
 * Created by DucHH on 21/11/25
 */

interface TaskRepository {
  suspend fun getTasks(userId: String): Result<TaskList, AppError>

  suspend fun completeTask(
    userId: String,
    taskId: String,
    status: String,
  ): Result<Task, AppError>

  suspend fun updateTask(
    userId: String,
    taskId: String,
    description: String? = null,
    priority: String? = null,
    assignee: String? = null,
  ): Result<Task, AppError>

  suspend fun sendReminders(
    userId: String,
    taskIds: List<String>,
  ): Result<SendRemindersResult, AppError>
}
