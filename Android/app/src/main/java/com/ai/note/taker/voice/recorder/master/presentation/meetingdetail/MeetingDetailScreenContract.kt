package com.ai.note.taker.voice.recorder.master.presentation.meetingdetail

import com.ai.note.domain.model.Meeting

/*
 * Created by DucHH on 18/11/25
 */

sealed interface MeetingDetailUiState {
  data object Loading : MeetingDetailUiState
  data class Success(
    val meeting: Meeting,
    val summary: String? = null,
    val transcript: String? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0,
    val duration: Long = 0,
    val playbackSpeed: Float = 1.0f,
    val showMenu: Boolean = false,
    val showUpdateSheet: Boolean = false,
    val showDeleteSheet: Boolean = false,
  ) : MeetingDetailUiState
  data class Error(val message: String) : MeetingDetailUiState
}

sealed interface MeetingDetailEvent {
  data object OnBackClick : MeetingDetailEvent
  data object OnCopyClick : MeetingDetailEvent
  data object OnMenuClick : MeetingDetailEvent
  data object OnUpdateMeetingClick : MeetingDetailEvent
  data object OnDeleteMeetingClick : MeetingDetailEvent
  data object OnDismissUpdateSheet : MeetingDetailEvent
  data object OnDismissDeleteSheet : MeetingDetailEvent
  data class OnConfirmUpdate(val title: String, val description: String) : MeetingDetailEvent
  data object OnConfirmDelete : MeetingDetailEvent
  data object OnPlayPauseClick : MeetingDetailEvent
  data object OnRewindClick : MeetingDetailEvent
  data object OnForwardClick : MeetingDetailEvent
  data class OnSpeedChange(val speed: Float) : MeetingDetailEvent
  data class OnSeek(val position: Long) : MeetingDetailEvent
  data class OnRateSummary(val rating: Int) : MeetingDetailEvent
  data class OnRateTranscript(val rating: Int) : MeetingDetailEvent
  data class OnSendMessage(val message: String) : MeetingDetailEvent
  data object OnExpandOverview : MeetingDetailEvent
}

