package com.ai.note.data.remote

import com.ai.note.data.remote.request.CompleteTaskRequestDto
import com.ai.note.data.remote.request.SendRemindersRequestDto
import com.ai.note.data.remote.request.UpdateTaskRequestDto
import com.ai.note.data.remote.response.CompleteTaskResponse
import com.ai.note.data.remote.response.SendRemindersResponse
import com.ai.note.data.remote.response.TaskListResponse
import com.ai.note.data.remote.response.UpdateTaskResponse
import retrofit2.Retrofit
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

/*
 * Created by DucHH on 21/11/25
 */
interface TaskService {
  @GET("/api/tasks")
  suspend fun getTasks(
    @Query("userId") userId: String,
  ): TaskListResponse

  @PUT("/api/tasks/complete")
  suspend fun completeTask(
    @Body request: CompleteTaskRequestDto,
  ): CompleteTaskResponse

  @PUT("/api/tasks/update")
  suspend fun updateTask(
    @Body request: UpdateTaskRequestDto,
  ): UpdateTaskResponse

  @POST("/api/tasks/reminders")
  suspend fun sendReminders(
    @Body request: SendRemindersRequestDto,
  ): SendRemindersResponse

  companion object {
    operator fun invoke(retrofit: Retrofit): TaskService = retrofit.create()
  }
}

