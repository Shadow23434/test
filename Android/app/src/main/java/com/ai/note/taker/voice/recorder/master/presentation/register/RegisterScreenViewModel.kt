package com.ai.note.taker.voice.recorder.master.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.request.RegisterRequest
import com.ai.note.domain.repository.AuthRepository
import com.github.michaelbull.result.fold
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/*
 * Created by DucHH on 17/11/25
 */
@HiltViewModel
class RegisterScreenViewModel @Inject constructor(
  private val authRepository: AuthRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
  val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

  fun onEvent(event: RegisterEvent) {
    when (event) {
      is RegisterEvent.OnRegisterClick -> {
        register(
          gmail = event.gmail,
          password = event.password,
          fullName = event.fullName,
          phone = event.phone,
          date = event.date,
        )
      }
      RegisterEvent.OnResetState -> {
        _uiState.value = RegisterUiState.Idle
      }
    }
  }

  private fun register(
    gmail: String,
    password: String,
    fullName: String,
    phone: String,
    date: String,
  ) {
    viewModelScope.launch {
      _uiState.value = RegisterUiState.Loading
      
      authRepository.register(
        RegisterRequest(
          gmail = gmail,
          password = password,
          fullName = fullName,
          phone = phone.ifBlank { null },
          date = date.ifBlank { null },
        ),
      ).fold(
        success = {
          Timber.tag("RegisterVM").d("Register success: $it")
          _uiState.value = RegisterUiState.Success("Registration successful!")
        },
        failure = { error ->
          Timber.tag("RegisterVM").e(error, "Register failed")
          _uiState.value = RegisterUiState.Error(getErrorMessage(error))
        },
      )
    }
  }

  private fun getErrorMessage(error: AppError): String {
    return when (error) {
      is AppError.ApiException.NetworkException -> "Network error. Please check your connection."
      is AppError.ApiException.ServerException -> error.cause?.message ?: "Server error (${error.statusCode}). Please try again."
      is AppError.ApiException.TimeoutException -> "Request timeout. Please try again."
      is AppError.ApiException.UnknownException -> "Unknown API error: ${error.message ?: "Unknown error"}"
      is AppError.LocalStorageException -> "Storage error: ${error.message ?: "Unknown error"}"
      is AppError.UnknownException -> "Unknown error: ${error.message ?: "Unknown error"}"
      else -> "Registration failed: ${error.message ?: "Unknown error"}"
    }
  }
}
