package com.ai.note.taker.voice.recorder.master.presentation.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/*
 * Created by DucHH on 17/11/25
 */

@Composable
fun LoginScreen(
  onNavigateToRegister: () -> Unit,
  onLoginSuccess: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: LoginScreenViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  LoginScreenContent(
    uiState = uiState,
    onEvent = viewModel::onEvent,
    onNavigateToRegister = onNavigateToRegister,
    onLoginSuccess = onLoginSuccess,
    modifier = modifier,
  )
}
