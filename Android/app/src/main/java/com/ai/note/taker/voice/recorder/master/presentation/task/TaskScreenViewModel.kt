package com.ai.note.taker.voice.recorder.master.presentation.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Task
import com.ai.note.domain.repository.LocalPreferencesRepository
import com.ai.note.domain.usecase.GetEmployeesUseCase
import com.ai.note.domain.usecase.GetTasksUseCase
import com.ai.note.domain.usecase.SendRemindersUseCase
import com.ai.note.domain.usecase.UpdateTaskUseCase
import com.github.michaelbull.result.fold
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/*
 * Created by DucHH on 21/11/25
 */

@HiltViewModel
class TaskScreenViewModel @Inject constructor(
  private val getTasksUseCase: GetTasksUseCase,
  private val updateTaskUseCase: UpdateTaskUseCase,
  private val sendRemindersUseCase: SendRemindersUseCase,
  private val getEmployeesUseCase: GetEmployeesUseCase,
  private val localPreferencesRepository: LocalPreferencesRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow<TaskUiState>(TaskUiState.Loading)
  val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

  private val _sideEffect = Channel<TaskSideEffect>()
  val sideEffect = _sideEffect.receiveAsFlow()

  private var cachedUserId: String = ""

  init {
    loadTasks()
  }

  fun onEvent(event: TaskEvent) {
    when (event) {
      TaskEvent.OnRefresh -> loadTasks()
      is TaskEvent.OnTaskItemClick -> handleTaskClick(event.task)
      is TaskEvent.OnTaskLongPress -> handleTaskLongPress(event.task)
      is TaskEvent.OnTaskSelectionToggle -> toggleTaskSelection(event.taskId)
      TaskEvent.OnCancelSelection -> cancelSelection()
      TaskEvent.OnSendReminders -> sendReminders()
      is TaskEvent.OnUpdateTask -> updateTask(event)
      is TaskEvent.OnShowUpdateDialog -> showUpdateDialog(event.task)
      TaskEvent.OnDismissUpdateDialog -> {}
    }
  }

  private fun handleTaskClick(task: Task) {
    val currentState = _uiState.value
    if (currentState is TaskUiState.Success && currentState.isSelectionMode) {
      toggleTaskSelection(task.taskId)
    } else {
      Timber.tag("TaskVM").d("Task item clicked: ${task.taskId}")
    }
  }

  private fun handleTaskLongPress(task: Task) {
    val currentState = _uiState.value
    if (currentState is TaskUiState.Success && !currentState.isSelectionMode) {
      _uiState.value = currentState.copy(
        isSelectionMode = true,
        selectedTaskIds = setOf(task.taskId),
      )
    }
  }

  private fun toggleTaskSelection(taskId: String) {
    val currentState = _uiState.value
    if (currentState is TaskUiState.Success) {
      val newSelectedIds = if (taskId in currentState.selectedTaskIds) {
        currentState.selectedTaskIds - taskId
      } else {
        currentState.selectedTaskIds + taskId
      }

      _uiState.value = currentState.copy(
        selectedTaskIds = newSelectedIds,
        isSelectionMode = newSelectedIds.isNotEmpty(),
      )
    }
  }

  private fun cancelSelection() {
    val currentState = _uiState.value
    if (currentState is TaskUiState.Success) {
      _uiState.value = currentState.copy(
        isSelectionMode = false,
        selectedTaskIds = emptySet(),
      )
    }
  }

  private fun showUpdateDialog(task: Task) {
    viewModelScope.launch {
      _sideEffect.send(TaskSideEffect.ShowUpdateDialog(task))
    }
  }

  private fun updateTask(event: TaskEvent.OnUpdateTask) {
    viewModelScope.launch {
      val currentState = _uiState.value
      if (currentState !is TaskUiState.Success) return@launch

      _uiState.value = currentState.copy(isUpdatingTask = true)

      updateTaskUseCase(
        userId = cachedUserId,
        taskId = event.taskId,
        description = event.description,
        priority = event.priority,
        assignee = event.assignee,
      ).fold(
        success = {
          Timber.tag("TaskVM").d("Task updated successfully")
          _sideEffect.send(TaskSideEffect.ShowToast("Task updated successfully"))
          loadTasks()
        },
        failure = { error ->
          Timber.tag("TaskVM").e(error, "Update task failed")
          _sideEffect.send(TaskSideEffect.ShowToast("Update failed: ${getErrorMessage(error)}"))
          _uiState.value = currentState.copy(isUpdatingTask = false)
        },
      )
    }
  }

  private fun sendReminders() {
    viewModelScope.launch {
      val currentState = _uiState.value
      if (currentState !is TaskUiState.Success || currentState.selectedTaskIds.isEmpty()) {
        _sideEffect.send(TaskSideEffect.ShowToast("Please select at least one task"))
        return@launch
      }

      _uiState.value = currentState.copy(isSendingReminders = true)

      sendRemindersUseCase(
        userId = cachedUserId,
        taskIds = currentState.selectedTaskIds.toList(),
      ).fold(
        success = { result ->
          val sentCount = result.results.count { it.status == "sent" }
          val failedCount = result.results.count { it.status == "failed" }
          val skippedCount = result.results.count { it.status == "skipped" }

          val message = buildString {
            append("Reminders: ")
            if (sentCount > 0) append("$sentCount sent")
            if (failedCount > 0) {
              if (sentCount > 0) append(", ")
              append("$failedCount failed")
            }
            if (skippedCount > 0) {
              if (sentCount > 0 || failedCount > 0) append(", ")
              append("$skippedCount skipped")
            }
          }

          Timber.tag("TaskVM").d("Send reminders result: $message")
          _sideEffect.send(TaskSideEffect.ShowToast(message))

          _uiState.value = currentState.copy(
            isSendingReminders = false,
            isSelectionMode = false,
            selectedTaskIds = emptySet(),
          )
        },
        failure = { error ->
          Timber.tag("TaskVM").e(error, "Send reminders failed")
          _sideEffect.send(TaskSideEffect.ShowToast("Send failed: ${getErrorMessage(error)}"))
          _uiState.value = currentState.copy(isSendingReminders = false)
        },
      )
    }
  }

  private fun loadTasks() {
    viewModelScope.launch {
      // Preserve current employees list BEFORE setting to Loading
      val currentState = _uiState.value
      val preservedEmployees = if (currentState is TaskUiState.Success) {
        currentState.employees
      } else {
        com.ai.note.domain.model.EmployeeList(emptyList())
      }

      _uiState.value = TaskUiState.Loading

      // Get userId from LocalPreferencesRepository
      val userId = localPreferencesRepository.getUserId().first()

      if (userId.isEmpty()) {
        Timber.tag("TaskVM").w("UserId is empty, user not logged in")
        _uiState.value = TaskUiState.Unauthorized
        return@launch
      }

      cachedUserId = userId
      Timber.tag("TaskVM").d("Loading tasks for userId: $userId")

      getTasksUseCase(userId).fold(
        success = { taskList ->
          Timber.tag("TaskVM").d("Load tasks success: ${taskList.tasks.size} tasks")
          // Use preserved employees list
          _uiState.value = TaskUiState.Success(tasks = taskList.tasks, employees = preservedEmployees)
          // Load employees after tasks are loaded successfully
          fetchEmployees()
        },
        failure = { error ->
          Timber.tag("TaskVM").e(error, "Load tasks failed")

          if (error is AppError.ApiException.ServerException && (error.statusCode == 401 || error.statusCode == 403)) {
            Timber.tag("TaskVM").d("Token expired (${error.statusCode}), unauthorized")
            _uiState.value = TaskUiState.Unauthorized
          } else {
            _uiState.value = TaskUiState.Error(getErrorMessage(error))
          }
        },
      )
    }
  }

  private fun fetchEmployees() {
    viewModelScope.launch {
      getEmployeesUseCase().fold(
        success = { employeeList ->
          Timber.tag("TaskVM").d("Fetched employees: ${employeeList.employees.size} employees")
          val currentState = _uiState.value
          if (currentState is TaskUiState.Success) {
            // Update existing Success state with employees
            _uiState.value = currentState.copy(employees = employeeList)
          }
        },
        failure = { error ->
          Timber.tag("TaskVM").e(error, "Failed to fetch employees")
        }
      )
    }
  }

  private fun getErrorMessage(error: AppError): String {
    return when (error) {
      is AppError.ApiException.NetworkException -> "Network error. Please check your connection."
      is AppError.ApiException.ServerException -> "Server error (${error.statusCode}). Please try again."
      is AppError.ApiException.TimeoutException -> "Request timeout. Please try again."
      is AppError.ApiException.UnknownException -> "Unknown API error: ${error.message ?: "Unknown error"}"
      is AppError.LocalStorageException -> "Storage error: ${error.message ?: "Unknown error"}"
      is AppError.UnknownException -> "Unknown error: ${error.message ?: "Unknown error"}"
      else -> "Load tasks failed: ${error.message ?: "Unknown error"}"
    }
  }
}
