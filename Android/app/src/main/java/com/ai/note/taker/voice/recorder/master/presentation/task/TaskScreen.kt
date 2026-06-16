package com.ai.note.taker.voice.recorder.master.presentation.task

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ai.note.domain.model.Task

/*
 * Created by DucHH on 21/11/25
 */

@Composable
fun TaskScreen(
  onNavigateToTaskDetail: (Task) -> Unit,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: TaskScreenViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  LaunchedEffect(Unit) {
    viewModel.sideEffect.collect { effect ->
      when (effect) {
        is TaskSideEffect.ShowToast -> {
          Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
        }
        is TaskSideEffect.ShowUpdateDialog -> {
          // Handled in TaskScreenContent
        }
      }
    }
  }

  TaskScreenContent(
    uiState = uiState,
    onEvent = viewModel::onEvent,
    onNavigateToTaskDetail = onNavigateToTaskDetail,
    onLogout = onLogout,
    modifier = modifier,
  )
}

