package com.ai.note.taker.voice.recorder.master.presentation.taskdetail

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ai.note.domain.model.Task
import com.ai.note.taker.voice.recorder.master.presentation.theme.LightGrayBackground
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue2
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * Created by DucHH on 21/11/25
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreenContent(
  task: Task,
  employees: List<com.ai.note.domain.model.Employee>,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // Helper function to get employee info from UUID
  val getEmployeeInfo = { id: String ->
    val employee = employees.find { it.id == id }
    if (employee != null) {
      val platform = when {
        employee.uidPlatform.startsWith("clickup_", ignoreCase = true) -> "ClickUp"
        employee.platform == 1 -> "Telegram"
        else -> "Zalo"
      }
      "${employee.name} ($platform)"
    } else {
      id
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Task Details",
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
            ),
          )
        },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.White,
          titleContentColor = Color.Black,
          navigationIconContentColor = PrimaryBlue2,
        ),
      )
    },
    modifier = modifier,
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(LightGrayBackground)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      TaskDetailCard(
        title = "Description",
        content = task.description,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        TaskInfoCard(
          title = "Priority",
          content = task.priority.uppercase(),
          modifier = Modifier.weight(1f),
          contentColor = when (task.priority.lowercase()) {
            "high" -> Color(0xFFFF5252)
            "medium" -> Color(0xFFFFB74D)
            "low" -> Color(0xFF81C784)
            else -> Color.Gray
          },
        )
        TaskInfoCard(
          title = "Task ID",
          content = task.taskId.take(8),
          modifier = Modifier.weight(1f),
        )
      }

      TaskDetailCard(
        title = "Assignee",
        content = getEmployeeInfo(task.assignee),
      )

      TaskDetailCard(
        title = "Reporter",
        content = task.reporter?.let { getEmployeeInfo(it) } ?: "N/A",
      )

      if (task.taskIdPlatform.isNotBlank()) {
        // Parse platform from taskIdPlatform
        val platformName = when {
          task.taskIdPlatform.startsWith("clickup_", ignoreCase = true) -> "🔷 ClickUp"
          task.taskIdPlatform.startsWith("telegram_", ignoreCase = true) -> "📱 Telegram"
          task.taskIdPlatform.startsWith("zalo_", ignoreCase = true) -> "💬 Zalo"
          else -> task.taskIdPlatform
        }

        TaskDetailCard(
          title = "Platform",
          content = platformName,
        )
      }

      TaskDetailCard(
        title = "Created At",
        content = formatDetailDateTime(task.createdAt),
      )

      TaskDetailCard(
        title = "Updated At",
        content = formatDetailDateTime(task.updatedAt),
      )
    }
  }
}

@Composable
fun TaskDetailCard(
  title: String,
  content: String,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(
      containerColor = Color.White,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    shape = RoundedCornerShape(12.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(
          color = Color.Gray,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
        ),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = content,
        style = MaterialTheme.typography.bodyLarge.copy(
          fontWeight = FontWeight.Medium,
        ),
      )
    }
  }
}

@Composable
fun TaskInfoCard(
  title: String,
  content: String,
  modifier: Modifier = Modifier,
  contentColor: Color = Color.Black,
) {
  Card(
    modifier = modifier,
    colors = CardDefaults.cardColors(
      containerColor = Color.White,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    shape = RoundedCornerShape(12.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(
          color = Color.Gray,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
        ),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = content,
        style = MaterialTheme.typography.bodyLarge.copy(
          fontWeight = FontWeight.Bold,
          color = contentColor,
          fontSize = 16.sp,
        ),
      )
    }
  }
}

fun formatDetailDateTime(dateString: String): String {
  return try {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
    val date = inputFormat.parse(dateString) ?: Date()
    // Add 7 hours for Vietnam timezone (UTC+7)
    val vietnamDate = Date(date.time + 7 * 60 * 60 * 1000)
    val outputFormat = SimpleDateFormat("EEEE, MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
    outputFormat.format(vietnamDate)
  } catch (e: Exception) {
    dateString
  }
}
