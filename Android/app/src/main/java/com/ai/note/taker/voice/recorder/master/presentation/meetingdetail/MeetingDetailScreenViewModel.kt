package com.ai.note.taker.voice.recorder.master.presentation.meetingdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.request.UpdateMeetingRequest
import com.ai.note.domain.repository.MeetingRepository
import com.github.michaelbull.result.fold
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/*
 * Created by DucHH on 18/11/25
 */
@HiltViewModel
class MeetingDetailScreenViewModel @Inject constructor(
  private val meetingRepository: MeetingRepository,
  savedStateHandle: SavedStateHandle,
) : ViewModel() {

  private val meetingId: String = checkNotNull(savedStateHandle["meetingId"])

  private val _uiState = MutableStateFlow<MeetingDetailUiState>(MeetingDetailUiState.Loading)
  val uiState: StateFlow<MeetingDetailUiState> = _uiState.asStateFlow()

  private val _deleteSuccess = MutableSharedFlow<Boolean>()
  val deleteSuccess: SharedFlow<Boolean> = _deleteSuccess.asSharedFlow()

  private val _updateSuccess = MutableSharedFlow<Boolean>()
  val updateSuccess: SharedFlow<Boolean> = _updateSuccess.asSharedFlow()

  private val _errorMessage = MutableSharedFlow<String>()
  val errorMessage: SharedFlow<String> = _errorMessage.asSharedFlow()

  init {
    loadMeetingDetail()
  }

  fun onEvent(event: MeetingDetailEvent) {
    when (event) {
      MeetingDetailEvent.OnBackClick -> {
        Timber.tag("MeetingDetailVM").d("Back clicked")
      }
      MeetingDetailEvent.OnCopyClick -> {
        Timber.tag("MeetingDetailVM").d("Copy clicked")
      }
      MeetingDetailEvent.OnMenuClick -> {
        toggleMenu()
      }
      MeetingDetailEvent.OnUpdateMeetingClick -> {
        showUpdateSheet()
      }
      MeetingDetailEvent.OnDeleteMeetingClick -> {
        showDeleteSheet()
      }
      MeetingDetailEvent.OnDismissUpdateSheet -> {
        dismissUpdateSheet()
      }
      MeetingDetailEvent.OnDismissDeleteSheet -> {
        dismissDeleteSheet()
      }
      is MeetingDetailEvent.OnConfirmUpdate -> {
        confirmUpdateMeeting(event.title, event.description)
      }
      MeetingDetailEvent.OnConfirmDelete -> {
        confirmDeleteMeeting()
      }
      MeetingDetailEvent.OnPlayPauseClick -> {
        togglePlayPause()
      }
      MeetingDetailEvent.OnRewindClick -> {
        rewind()
      }
      MeetingDetailEvent.OnForwardClick -> {
        forward()
      }
      is MeetingDetailEvent.OnSpeedChange -> {
        changeSpeed(event.speed)
      }
      is MeetingDetailEvent.OnSeek -> {
        seek(event.position)
      }
      is MeetingDetailEvent.OnRateSummary -> {
        Timber.tag("MeetingDetailVM").d("Rate summary: ${event.rating}")
      }
      is MeetingDetailEvent.OnRateTranscript -> {
        Timber.tag("MeetingDetailVM").d("Rate transcript: ${event.rating}")
      }
      is MeetingDetailEvent.OnSendMessage -> {
        Timber.tag("MeetingDetailVM").d("Send message: ${event.message}")
      }
      MeetingDetailEvent.OnExpandOverview -> {
        Timber.tag("MeetingDetailVM").d("Expand overview")
      }
    }
  }

  private fun loadMeetingDetail() {
    viewModelScope.launch {
      _uiState.value = MeetingDetailUiState.Loading

      meetingRepository.getMeetingById(meetingId).fold(
        success = { meeting ->
          Timber.tag("MeetingDetailVM").d("Load meeting detail success: $meeting")
          _uiState.value = MeetingDetailUiState.Success(
            meeting = meeting,
            summary = meeting.description,
            transcript = meeting.filePath,
          )
        },
        failure = { error ->
          Timber.tag("MeetingDetailVM").e(error, "Load meeting detail failed")
          _uiState.value = MeetingDetailUiState.Error(getErrorMessage(error))
        },
      )
    }
  }

  private fun togglePlayPause() {
    val currentState = _uiState.value
    if (currentState is MeetingDetailUiState.Success) {
      _uiState.value = currentState.copy(isPlaying = !currentState.isPlaying)
    }
  }

  private fun toggleMenu() {
    val currentState = _uiState.value
    if (currentState is MeetingDetailUiState.Success) {
      _uiState.value = currentState.copy(showMenu = !currentState.showMenu)
    }
  }

  private fun showUpdateSheet() {
    val currentState = _uiState.value
    if (currentState is MeetingDetailUiState.Success) {
      _uiState.value = currentState.copy(showUpdateSheet = true, showMenu = false)
    }
  }

  private fun showDeleteSheet() {
    val currentState = _uiState.value
    if (currentState is MeetingDetailUiState.Success) {
      _uiState.value = currentState.copy(showDeleteSheet = true, showMenu = false)
    }
  }

  private fun dismissUpdateSheet() {
    val currentState = _uiState.value
    if (currentState is MeetingDetailUiState.Success) {
      _uiState.value = currentState.copy(showUpdateSheet = false)
    }
  }

  private fun dismissDeleteSheet() {
    val currentState = _uiState.value
    if (currentState is MeetingDetailUiState.Success) {
      _uiState.value = currentState.copy(showDeleteSheet = false)
    }
  }

  private fun confirmUpdateMeeting(title: String, description: String) {
    viewModelScope.launch {
      val currentState = _uiState.value
      if (currentState is MeetingDetailUiState.Success) {
        Timber.tag("MeetingDetailVM").d("Update meeting: $meetingId, title: $title, description: $description")

        val request = UpdateMeetingRequest(
          title = title.takeIf { it.isNotBlank() },
          description = description.takeIf { it.isNotBlank() },
        )

        meetingRepository.updateMeeting(
          meetingId = meetingId,
          request = request,
        ).fold(
          success = { updatedMeeting ->
            Timber.tag("MeetingDetailVM").d("Update meeting success: $updatedMeeting")
            _uiState.value = currentState.copy(
              meeting = updatedMeeting,
              showUpdateSheet = false,
            )
            _updateSuccess.emit(true)
          },
          failure = { error ->
            Timber.tag("MeetingDetailVM").e(error, "Update meeting failed")
            _uiState.value = currentState.copy(showUpdateSheet = false)
            _errorMessage.emit("Failed to update meeting: ${getErrorMessage(error)}")
          },
        )
      }
    }
  }

  private fun confirmDeleteMeeting() {
    viewModelScope.launch {
      Timber.tag("MeetingDetailVM").d("Delete meeting: $meetingId")
      meetingRepository.deleteMeeting(meetingId).fold(
        success = {
          Timber.tag("MeetingDetailVM").d("Delete meeting success")
          _deleteSuccess.emit(true)
        },
        failure = { error ->
          Timber.tag("MeetingDetailVM").e(error, "Delete meeting failed")
          val currentState = _uiState.value
          if (currentState is MeetingDetailUiState.Success) {
            _uiState.value = currentState.copy(showDeleteSheet = false)
          }
          _errorMessage.emit("Failed to delete meeting: ${getErrorMessage(error)}")
        },
      )
    }
  }

  private fun rewind() {
    val currentState = _uiState.value
    if (currentState is MeetingDetailUiState.Success) {
      val newPosition = maxOf(0, currentState.currentPosition - 5000)
      _uiState.value = currentState.copy(currentPosition = newPosition)
    }
  }

  private fun forward() {
    val currentState = _uiState.value
    if (currentState is MeetingDetailUiState.Success) {
      val newPosition = minOf(currentState.duration, currentState.currentPosition + 5000)
      _uiState.value = currentState.copy(currentPosition = newPosition)
    }
  }

  private fun changeSpeed(speed: Float) {
    val currentState = _uiState.value
    if (currentState is MeetingDetailUiState.Success) {
      _uiState.value = currentState.copy(playbackSpeed = speed)
    }
  }

  private fun seek(position: Long) {
    val currentState = _uiState.value
    if (currentState is MeetingDetailUiState.Success) {
      _uiState.value = currentState.copy(currentPosition = position)
    }
  }

  private fun getErrorMessage(error: AppError): String {
    return when (error) {
      is AppError.ApiException.NetworkException -> "Network error. Please check your connection."
      is AppError.ApiException.ServerException -> "Server error (${error.statusCode}). Please try again."
      is AppError.ApiException.TimeoutException -> "Request timeout. Please try again."
      is AppError.ApiException.UnknownException -> "Unknown API error: ${error.message ?: "Unknown error"}"
      is AppError.LocalStorageException -> "Storage error: ${error.message ?: "Unknown error"}"
      is AppError.UnknownException -> "Unknown error: ${error.message ?: "Unknown error"}"
      else -> "Load meeting failed: ${error.message ?: "Unknown error"}"
    }
  }
}

