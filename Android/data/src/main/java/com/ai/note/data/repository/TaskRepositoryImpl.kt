package com.ai.note.data.repository

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.datasource.remote.TaskRemoteDataSource
import com.ai.note.data.mapper.toSendRemindersDomain
import com.ai.note.data.mapper.toTaskDomain
import com.ai.note.data.mapper.toTaskListDomain
import com.ai.note.data.remote.request.CompleteTaskRequestDto
import com.ai.note.data.remote.request.SendRemindersRequestDto
import com.ai.note.data.remote.request.UpdateTaskRequestDto
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.SendRemindersResult
import com.ai.note.domain.model.Task
import com.ai.note.domain.model.TaskList
import com.ai.note.domain.repository.TaskRepository
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
 * Created by DucHH on 21/11/25
 */

internal class TaskRepositoryImpl @Inject constructor(
  private val appCoroutineDispatchers: AppCoroutineDispatchers,
  private val taskRemoteDataSource: TaskRemoteDataSource,
) : TaskRepository {

  override suspend fun getTasks(userId: String): Result<TaskList, AppError> =
    withContext(appCoroutineDispatchers.io) {
      taskRemoteDataSource.getTasks(userId).map { it.toTaskListDomain() }
    }

  override suspend fun completeTask(
    userId: String,
    taskId: String,
    status: String,
  ): Result<Task, AppError> =
    withContext(appCoroutineDispatchers.io) {
      taskRemoteDataSource.completeTask(
        CompleteTaskRequestDto(
          userId = userId,
          taskId = taskId,
          status = status,
        ),
      ).map { it.toTaskDomain() }
    }

  override suspend fun updateTask(
    userId: String,
    taskId: String,
    description: String?,
    priority: String?,
    assignee: String?,
  ): Result<Task, AppError> =
    withContext(appCoroutineDispatchers.io) {
      taskRemoteDataSource.updateTask(
        UpdateTaskRequestDto(
          userId = userId,
          taskId = taskId,
          description = description,
          priority = priority,
          assignee = assignee,
        ),
      ).map { it.toTaskDomain() }
    }

  override suspend fun sendReminders(
    userId: String,
    taskIds: List<String>,
  ): Result<SendRemindersResult, AppError> =
    withContext(appCoroutineDispatchers.io) {
      taskRemoteDataSource.sendReminders(
        SendRemindersRequestDto(
          userId = userId,
          taskIds = taskIds,
        ),
      ).map { it.toSendRemindersDomain() }
    }
}

