package com.ai.note.taker.voice.recorder.master.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/*
 * Created by DucHH on 17/11/25
 */

@Composable
fun HomeScreen(
  onLogout: () -> Unit,
  onNavigateToSettings: () -> Unit,
  onNavigateToTasks: () -> Unit,
  onNavigateToMeetingDetail: (String) -> Unit,
  onNavigateToRecordAudio: (String, String) -> Unit,
  onNavigateToLanguageSelection: (String, (String) -> Unit) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: HomeScreenViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val dialogState by viewModel.dialogState.collectAsStateWithLifecycle()

  // Reload meetings when screen is resumed and clear search
  LaunchedEffect(Unit) {
    viewModel.onEvent(HomeEvent.OnClearSearch)
  }

  HomeScreenContent(
    uiState = uiState,
    dialogState = dialogState,
    onEvent = viewModel::onEvent,
    onLogout = onLogout,
    onNavigateToSettings = onNavigateToSettings,
    onNavigateToTasks = onNavigateToTasks,
    onNavigateToMeetingDetail = onNavigateToMeetingDetail,
    onNavigateToRecordAudio = onNavigateToRecordAudio,
    onNavigateToLanguageSelection = onNavigateToLanguageSelection,
    modifier = modifier,
  )
}
