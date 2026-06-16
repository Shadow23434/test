package com.ai.note.taker.voice.recorder.master.presentation.register

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/*
 * Created by DucHH on 17/11/25
 */

@Composable
fun RegisterScreen(
  onNavigateToLogin: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: RegisterScreenViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  RegisterScreenContent(
    uiState = uiState,
    onEvent = viewModel::onEvent,
    onNavigateToLogin = onNavigateToLogin,
    modifier = modifier,
  )
}
