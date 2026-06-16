package com.ai.note.data.datasource.remote

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.mapper.either.RemoteErrorMapper
import com.ai.note.data.mapper.either.catchingApiException
import com.ai.note.data.remote.TaskService
import com.ai.note.data.remote.request.CompleteTaskRequestDto
import com.ai.note.data.remote.request.SendRemindersRequestDto
import com.ai.note.data.remote.request.UpdateTaskRequestDto
import com.ai.note.data.remote.response.CompleteTaskResponse
import com.ai.note.data.remote.response.SendRemindersResponse
import com.ai.note.data.remote.response.TaskListResponse
import com.ai.note.data.remote.response.UpdateTaskResponse
import com.ai.note.domain.model.AppError.ApiException
import com.github.michaelbull.result.Result
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
 * Created by DucHH on 21/11/25
 */

interface TaskRemoteDataSource {
  suspend fun getTasks(userId: String): Result<TaskListResponse, ApiException>

  suspend fun completeTask(request: CompleteTaskRequestDto): Result<CompleteTaskResponse, ApiException>

  suspend fun updateTask(request: UpdateTaskRequestDto): Result<UpdateTaskResponse, ApiException>

  suspend fun sendReminders(request: SendRemindersRequestDto): Result<SendRemindersResponse, ApiException>
}

internal class TaskRemoteDataSourceImpl @Inject constructor(
  private val remoteErrorMapper: RemoteErrorMapper,
  private val coroutineDispatchers: AppCoroutineDispatchers,
  private val taskService: TaskService,
) : TaskRemoteDataSource {

  override suspend fun getTasks(userId: String): Result<TaskListResponse, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        taskService.getTasks(userId)
      }
    }

  override suspend fun completeTask(
    request: CompleteTaskRequestDto,
  ): Result<CompleteTaskResponse, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        taskService.completeTask(request)
      }
    }

  override suspend fun updateTask(
    request: UpdateTaskRequestDto,
  ): Result<UpdateTaskResponse, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        taskService.updateTask(request)
      }
    }

  override suspend fun sendReminders(
    request: SendRemindersRequestDto,
  ): Result<SendRemindersResponse, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        taskService.sendReminders(request)
      }
    }
}

