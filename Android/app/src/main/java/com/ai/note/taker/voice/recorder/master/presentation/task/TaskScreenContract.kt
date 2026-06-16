package com.ai.note.taker.voice.recorder.master.presentation.task

import com.ai.note.domain.model.Employee
import com.ai.note.domain.model.EmployeeList
import com.ai.note.domain.model.Task

/*
 * Created by DucHH on 21/11/25
 */

sealed interface TaskUiState {
  data object Loading : TaskUiState
  data class Success(
    val tasks: List<Task>,
    val employees: EmployeeList = EmployeeList(emptyList()),
    val isRefreshing: Boolean = false,
    val selectedTaskIds: Set<String> = emptySet(),
    val isSelectionMode: Boolean = false,
    val isSendingReminders: Boolean = false,
    val isUpdatingTask: Boolean = false,
  ) : TaskUiState
  data class Error(val message: String) : TaskUiState
  data object Unauthorized : TaskUiState
}

sealed interface TaskEvent {
  data object OnRefresh : TaskEvent
  data class OnTaskItemClick(val task: Task) : TaskEvent
  data class OnTaskLongPress(val task: Task) : TaskEvent
  data class OnTaskSelectionToggle(val taskId: String) : TaskEvent
  data object OnCancelSelection : TaskEvent
  data object OnSendReminders : TaskEvent
  data class OnUpdateTask(
    val taskId: String,
    val description: String?,
    val priority: String?,
    val assignee: String?,
  ) : TaskEvent
  data class OnShowUpdateDialog(val task: Task) : TaskEvent
  data object OnDismissUpdateDialog : TaskEvent
}

sealed interface TaskSideEffect {
  data class ShowToast(val message: String) : TaskSideEffect
  data class ShowUpdateDialog(val task: Task) : TaskSideEffect
}

