package com.ai.note.taker.voice.recorder.master.presentation.task

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ai.note.domain.model.Task
import com.ai.note.taker.voice.recorder.master.presentation.theme.LightGrayBackground
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue2
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * Created by DucHH on 21/11/25
 */

@Composable
fun TaskScreenContent(
  uiState: TaskUiState,
  onEvent: (TaskEvent) -> Unit,
  onNavigateToTaskDetail: (Task) -> Unit,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showUpdateDialog by remember { mutableStateOf<Task?>(null) }

  LaunchedEffect(uiState) {
    if (uiState is TaskUiState.Unauthorized) {
      onLogout()
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    floatingActionButton = {
      if (uiState is TaskUiState.Success && uiState.isSelectionMode && uiState.selectedTaskIds.isNotEmpty()) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SmallFloatingActionButton(
            onClick = { onEvent(TaskEvent.OnCancelSelection) },
            containerColor = MaterialTheme.colorScheme.error,
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Cancel Selection",
            )
          }

          FloatingActionButton(
            onClick = { onEvent(TaskEvent.OnSendReminders) },
            containerColor = PrimaryBlue,
          ) {
            if (uiState.isSendingReminders) {
              CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                strokeWidth = 2.dp,
              )
            } else {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Default.Send,
                  contentDescription = "Send Reminders",
                  tint = Color.White,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Send (${uiState.selectedTaskIds.size})",
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    },
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(LightGrayBackground),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color.White)
          .padding(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Tasks",
            style = MaterialTheme.typography.headlineMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 32.sp,
            ),
          )

          if (uiState is TaskUiState.Success && uiState.isSelectionMode) {
            Text(
              text = "${uiState.selectedTaskIds.size} selected",
              style = MaterialTheme.typography.bodyMedium.copy(
                color = PrimaryBlue,
                fontWeight = FontWeight.Bold,
              ),
            )
          }
        }
      }

      when (uiState) {
        is TaskUiState.Loading -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(32.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator()
          }
        }
        is TaskUiState.Unauthorized -> {
          // Will auto navigate to login
        }
        is TaskUiState.Success -> {
          if (uiState.tasks.isEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "No tasks yet",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray,
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(uiState.tasks) { task ->
                TaskItem(
                  task = task,
                  employees = (uiState as? TaskUiState.Success)?.employees?.employees ?: emptyList(),
                  isSelected = task.taskId in uiState.selectedTaskIds,
                  isSelectionMode = uiState.isSelectionMode,
                  onClick = {
                    onEvent(TaskEvent.OnTaskItemClick(task))
                    if (!uiState.isSelectionMode) {
                      onNavigateToTaskDetail(task)
                    }
                  },
                  onLongClick = {
                    onEvent(TaskEvent.OnTaskLongPress(task))
                  },
                  onEditClick = {
                    showUpdateDialog = task
                  },
                )
              }
            }
          }
        }
        is TaskUiState.Error -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(32.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "Error: ${uiState.message}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Red,
              )
              Spacer(modifier = Modifier.height(16.dp))
              TextButton(onClick = { onEvent(TaskEvent.OnRefresh) }) {
                Text("Retry")
              }
            }
          }
        }
      }
    }
  }

  showUpdateDialog?.let { task ->
    UpdateTaskDialog(
      task = task,
      employees = (uiState as? TaskUiState.Success)?.employees?.employees ?: emptyList(),
      onDismiss = { showUpdateDialog = null },
      onUpdate = { description, priority, assignee ->
        onEvent(
          TaskEvent.OnUpdateTask(
            taskId = task.taskId,
            description = description,
            priority = priority,
            assignee = assignee,
          ),
        )
        showUpdateDialog = null
      },
      isUpdating = (uiState as? TaskUiState.Success)?.isUpdatingTask == true,
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskItem(
  task: Task,
  employees: List<com.ai.note.domain.model.Employee>,
  isSelected: Boolean,
  isSelectionMode: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onEditClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // Helper function to get employee name from UUID
  val assigneeName = employees.find { it.id == task.assignee }?.name ?: task.assignee

  Card(
    modifier = modifier
      .fillMaxWidth()
      .combinedClickable(
        onClick = onClick,
        onLongClick = onLongClick,
      ),
    colors = CardDefaults.cardColors(
      containerColor = if (isSelected) Color(0xFFE3F2FD) else Color.White,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp),
    shape = RoundedCornerShape(12.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.Top,
    ) {
      if (isSelectionMode) {
        Checkbox(
          checked = isSelected,
          onCheckedChange = { onClick() },
          modifier = Modifier.padding(end = 8.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Text(
            text = task.description,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold,
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          PriorityBadge(priority = task.priority)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = formatDateTime(task.createdAt),
            style = MaterialTheme.typography.bodySmall.copy(
              color = Color.Gray,
            ),
          )
          Text(
            text = "Assignee: $assigneeName",
            style = MaterialTheme.typography.bodySmall.copy(
              color = PrimaryBlue2,
              fontWeight = FontWeight.Medium,
            ),
          )
        }
      }

      if (!isSelectionMode) {
        IconButton(
          onClick = onEditClick,
          modifier = Modifier.padding(start = 8.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "Edit Task",
            tint = PrimaryBlue,
          )
        }
      }
    }
  }
}

@Composable
fun PriorityBadge(
  priority: String,
  modifier: Modifier = Modifier,
) {
  val (backgroundColor, textColor) = when (priority.lowercase()) {
    "high" -> Color(0xFFFF5252) to Color.White
    "medium" -> Color(0xFFFFB74D) to Color.White
    "low" -> Color(0xFF81C784) to Color.White
    else -> Color.LightGray to Color.DarkGray
  }

  Box(
    modifier = modifier
      .background(backgroundColor, RoundedCornerShape(6.dp))
      .padding(horizontal = 8.dp, vertical = 4.dp),
  ) {
    Text(
      text = priority.uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(
        color = textColor,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
      ),
    )
  }
}

fun formatDateTime(dateString: String): String {
  return try {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
    val date = inputFormat.parse(dateString) ?: Date()
    // Add 7 hours for Vietnam timezone (UTC+7)
    val vietnamDate = Date(date.time + 7 * 60 * 60 * 1000)
    val outputFormat = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
    outputFormat.format(vietnamDate)
  } catch (e: Exception) {
    dateString
  }
}
