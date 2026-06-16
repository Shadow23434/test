package com.ai.note.taker.voice.recorder.master.presentation.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/*
 * Created by DucHH on 18/11/25
 */

@Composable
fun SettingsScreen(
  onLogout: () -> Unit,
  onNavigateToHome: () -> Unit = {},
  modifier: Modifier = Modifier,
  viewModel: SettingsViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  SettingsScreenContent(
    uiState = uiState,
    onEvent = viewModel::onEvent,
    onLogout = onLogout,
    onNavigateToHome = onNavigateToHome,
    modifier = modifier,
  )
}

