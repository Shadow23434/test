package com.ai.note.taker.voice.recorder.master.presentation.register

/*
 * Created by DucHH on 17/11/25
 */

sealed interface RegisterUiState {
  data object Idle : RegisterUiState
  data object Loading : RegisterUiState
  data class Success(val message: String) : RegisterUiState
  data class Error(val message: String) : RegisterUiState
}

sealed interface RegisterEvent {
  data class OnRegisterClick(
    val gmail: String,
    val password: String,
    val fullName: String,
    val phone: String,
    val date: String,
  ) : RegisterEvent
  data object OnResetState : RegisterEvent
}
