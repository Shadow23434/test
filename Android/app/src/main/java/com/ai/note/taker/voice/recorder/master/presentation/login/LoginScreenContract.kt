package com.ai.note.taker.voice.recorder.master.presentation.login

/*
 * Created by DucHH on 17/11/25
 */

sealed interface LoginUiState {
  data object Idle : LoginUiState
  data object Loading : LoginUiState
  data class Success(val message: String) : LoginUiState
  data class Error(val message: String) : LoginUiState
}

sealed interface LoginEvent {
  data class OnLoginClick(
    val gmail: String,
    val password: String,
  ) : LoginEvent
  data object OnResetState : LoginEvent
}