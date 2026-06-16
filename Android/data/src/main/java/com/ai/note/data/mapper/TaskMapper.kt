package com.ai.note.data.mapper

import com.ai.note.data.remote.response.CompleteTaskResponse
import com.ai.note.data.remote.response.SendRemindersResponse
import com.ai.note.data.remote.response.TaskListResponse
import com.ai.note.data.remote.response.TaskResponse
import com.ai.note.data.remote.response.UpdateTaskResponse
import com.ai.note.domain.model.ReminderResult
import com.ai.note.domain.model.SendRemindersResult
import com.ai.note.domain.model.Task
import com.ai.note.domain.model.TaskList

/*
 * Created by DucHH on 21/11/25
 */

fun TaskResponse.toTaskDomain() = Task(
  taskId = taskId,
  taskIdPlatform = taskIdPlatform ?: "",
  description = description,
  priority = priority,
  assignee = assignee,
  reporter = reporter,
  createdAt = createdAt,
  updatedAt = updatedAt,
)

fun TaskListResponse.toTaskListDomain() = TaskList(
  tasks = tasks.map { it.toTaskDomain() },
)

fun CompleteTaskResponse.toTaskDomain() = Task(
  taskId = task.taskId,
  taskIdPlatform = "",
  description = message,
  priority = task.status,
  assignee = "",
  reporter = null,
  createdAt = "",
  updatedAt = "",
)

fun UpdateTaskResponse.toTaskDomain() = task.toTaskDomain()

fun SendRemindersResponse.toSendRemindersDomain() = SendRemindersResult(
  results = results.map {
    ReminderResult(
      taskId = it.taskId,
      status = it.status,
      platform = it.platform,
      reason = it.reason,
      error = it.error,
    )
  },
)
