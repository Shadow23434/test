package com.ai.note.taker.voice.recorder.master.presentation.taskdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.ai.note.domain.model.Task
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/*
 * Created by DucHH on 21/11/25
 */

@Composable
fun TaskDetailScreen(
  task: Task,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // Get employees from repository (using collectAsState)
  val viewModel = hiltViewModel<TaskDetailViewModel>()
  val employees by viewModel.employees.collectAsStateWithLifecycle()

  TaskDetailScreenContent(
    task = task,
    employees = employees,
    onNavigateBack = onNavigateBack,
    modifier = modifier,
  )
}
