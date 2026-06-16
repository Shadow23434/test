package com.ai.note.taker.voice.recorder.master.presentation.home

import com.ai.note.domain.model.Meeting

/*
 * Created by DucHH on 17/11/25
 */

sealed interface HomeUiState {
  data object Loading : HomeUiState
  data class Success(
    val meetingsByDate: Map<String, List<Meeting>>,
    val isRefreshing: Boolean = false,
  ) : HomeUiState
  data class Error(val message: String) : HomeUiState
  data object Unauthorized : HomeUiState
}

data class CreateMeetingDialogState(
  val isVisible: Boolean = false,
  val title: String = "",
  val description: String = "",
)

sealed interface HomeEvent {
  data class OnSearchQueryChange(val query: String) : HomeEvent
  data object OnConnectCalendarClick : HomeEvent
  data object OnAllRecordingsClick : HomeEvent
  data class OnMeetingItemClick(val meetingId: String) : HomeEvent
  data object OnCreateRecordingClick : HomeEvent
  data object OnRefresh : HomeEvent
  data object OnClearSearch : HomeEvent
  data object OnLogoutClick : HomeEvent

  // Dialog events
  data object OnShowCreateMeetingDialog : HomeEvent
  data object OnDismissCreateMeetingDialog : HomeEvent
  data class OnDialogTitleChange(val title: String) : HomeEvent
  data class OnDialogDescriptionChange(val description: String) : HomeEvent
  data class OnConfirmCreateMeeting(val onSuccess: (String) -> Unit) : HomeEvent
}
