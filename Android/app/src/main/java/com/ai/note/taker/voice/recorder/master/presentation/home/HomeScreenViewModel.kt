package com.ai.note.taker.voice.recorder.master.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Meeting
import com.ai.note.domain.model.request.CreateMeetingRequest
import com.ai.note.domain.repository.MeetingRepository
import com.github.michaelbull.result.fold
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
class HomeScreenViewModel @Inject constructor(
  private val meetingRepository: MeetingRepository,
  private val localPreferencesRepository: com.ai.note.domain.repository.LocalPreferencesRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
  val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

  private val _dialogState = MutableStateFlow(CreateMeetingDialogState())
  val dialogState: StateFlow<CreateMeetingDialogState> = _dialogState.asStateFlow()

  private var currentSearchQuery: String = ""

  init {
    loadMeetings()
    // fetchUserProfile() // No longer needed, saved from login
  }

  fun onEvent(event: HomeEvent) {
    when (event) {
      is HomeEvent.OnSearchQueryChange -> {
        currentSearchQuery = event.query
        loadMeetings(query = event.query)
      }
      HomeEvent.OnConnectCalendarClick -> {
        Timber.tag("HomeVM").d("Connect calendar clicked")
      }
      HomeEvent.OnAllRecordingsClick -> {
        Timber.tag("HomeVM").d("All recordings clicked")
      }
      is HomeEvent.OnMeetingItemClick -> {
        Timber.tag("HomeVM").d("Meeting item clicked: ${event.meetingId}")
      }
      HomeEvent.OnCreateRecordingClick -> {
        Timber.tag("HomeVM").d("Create recording clicked")
      }
      HomeEvent.OnRefresh -> {
        loadMeetings(query = currentSearchQuery)
      }
      HomeEvent.OnClearSearch -> {
        currentSearchQuery = ""
        loadMeetings()
      }
      HomeEvent.OnLogoutClick -> {
        logout()
      }
      HomeEvent.OnShowCreateMeetingDialog -> {
        _dialogState.value = CreateMeetingDialogState(isVisible = true)
      }
      HomeEvent.OnDismissCreateMeetingDialog -> {
        _dialogState.value = CreateMeetingDialogState()
      }
      is HomeEvent.OnDialogTitleChange -> {
        _dialogState.value = _dialogState.value.copy(title = event.title)
      }
      is HomeEvent.OnDialogDescriptionChange -> {
        _dialogState.value = _dialogState.value.copy(description = event.description)
      }
      is HomeEvent.OnConfirmCreateMeeting -> {
        val title = _dialogState.value.title
        val description = _dialogState.value.description
        _dialogState.value = CreateMeetingDialogState()
        createMeeting(
          title = title,
          description = description,
          onSuccess = event.onSuccess
        )
      }
    }
  }

  private fun loadMeetings(query: String? = null) {
    viewModelScope.launch {
      _uiState.value = HomeUiState.Loading

      meetingRepository.listMeetings(
        page = 1,
        pageSize = 100,
        query = query?.ifBlank { null },
      ).fold(
        success = { meetingList ->
          Timber.tag("HomeVM").d("Load meetings success: ${meetingList.meetings.size} meetings")
          val groupedMeetings = groupMeetingsByDate(meetingList.meetings)
          _uiState.value = HomeUiState.Success(meetingsByDate = groupedMeetings)
        },
        failure = { error ->
          Timber.tag("HomeVM").e(error, "Load meetings failed")

          // Check if error is Unauthorized (401) or Forbidden (403)
          if (error is AppError.ApiException.ServerException && (error.statusCode == 401 || error.statusCode == 403)) {
            Timber.tag("HomeVM").d("Token expired (${error.statusCode}), logging out")
            logout()
            _uiState.value = HomeUiState.Unauthorized
          } else {
            _uiState.value = HomeUiState.Error(getErrorMessage(error))
          }
        },
      )
    }
  }

  private fun groupMeetingsByDate(meetings: List<Meeting>): Map<String, List<Meeting>> {
    return meetings.groupBy { meeting ->
      formatDateHeader(meeting.createdAt)
    }
  }

  private fun formatDateHeader(dateString: String): String {
    return try {
      val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
      val date = inputFormat.parse(dateString) ?: Date()
      // Add 7 hours for Vietnam timezone (UTC+7)
      val vietnamDate = Date(date.time + 7 * 60 * 60 * 1000)
      val outputFormat = SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault())
      outputFormat.format(vietnamDate)
    } catch (e: Exception) {
      Timber.tag("HomeVM").e(e, "Error formatting date")
      dateString
    }
  }

  private fun logout() {
    viewModelScope.launch {
      localPreferencesRepository.clearUserProfile().join()
      Timber.tag("HomeVM").d("Logged out successfully")
    }
  }

  fun createMeeting(
    title: String,
    description: String,
    onSuccess: (String) -> Unit
  ) {
    viewModelScope.launch {
      val request = CreateMeetingRequest(
        title = title.ifBlank { "New Recording" },
        description = description.ifBlank { "Voice recording" },
        meetingDate = null,
        filePath = null,
      )

      meetingRepository.createMeeting(request).fold(
        success = { meeting ->
          Timber.tag("HomeVM").d("Meeting created successfully: ${meeting.meetingId}")
          loadMeetings(query = currentSearchQuery) // Refresh list
          onSuccess(meeting.meetingId)
        },
        failure = { error ->
          Timber.tag("HomeVM").e(error, "Failed to create meeting")
        },
      )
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
      else -> "Load meetings failed: ${error.message ?: "Unknown error"}"
    }
  }
}
