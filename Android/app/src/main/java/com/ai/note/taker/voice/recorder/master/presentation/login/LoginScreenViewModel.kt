package com.ai.note.taker.voice.recorder.master.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.request.LoginRequest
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
class LoginScreenViewModel @Inject constructor(
  private val authRepository: AuthRepository,
  private val localPreferencesRepository: com.ai.note.domain.repository.LocalPreferencesRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
  val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

  fun onEvent(event: LoginEvent) {
    when (event) {
      is LoginEvent.OnLoginClick -> {
        login(
          gmail = event.gmail,
          password = event.password,
        )
      }
      LoginEvent.OnResetState -> {
        _uiState.value = LoginUiState.Idle
      }
    }
  }

  private fun login(
    gmail: String,
    password: String,
  ) {
    viewModelScope.launch {
      _uiState.value = LoginUiState.Loading

      authRepository.login(
        LoginRequest(
          gmail = gmail,
          password = password,
        ),
      ).fold(
        success = { loginResult ->
          Timber.tag("LoginVM").d("Login success: $loginResult")
          _uiState.value = LoginUiState.Success("Login successful!")
        },
        failure = { error ->
          Timber.tag("LoginVM").e(error, "Login failed")
          _uiState.value = LoginUiState.Error(getErrorMessage(error))
        },
      )
    }
  }

  private fun getErrorMessage(error: AppError): String {
    return when (error) {
      is AppError.ApiException.NetworkException -> "Lỗi kết nối mạng. Vui lòng kiểm tra kết nối."
      is AppError.ApiException.ServerException -> {
        "Tên đăng nhập hoặc mật khẩu không đúng"
      }
      is AppError.ApiException.TimeoutException -> "Hết thời gian chờ. Vui lòng thử lại."
      is AppError.ApiException.UnknownException -> "Tên đăng nhập hoặc mật khẩu không đúng"
      is AppError.LocalStorageException -> "Lỗi lưu trữ: ${error.message ?: "Lỗi không xác định"}"
      is AppError.UnknownException -> "Tên đăng nhập hoặc mật khẩu không đúng"
      else -> "Tên đăng nhập hoặc mật khẩu không đúng"
    }
  }
}
