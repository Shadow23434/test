package com.ai.note.taker.voice.recorder.master.presentation.recordaudio

import com.ai.note.domain.model.MarketInsights

/*
 * Created by DucHH on 19/11/25
 */

sealed interface RecordAudioUiState {
  data object Idle : RecordAudioUiState
  
  data class Recording(
    val elapsedTime: Int,
    val isPaused: Boolean = false,
    val showMarketInsightsDialog: Boolean = false,
    val marketInsights: MarketInsights? = null,
    val insightsList: List<MarketInsights> = emptyList(),
    val marketInsightsLoading: Boolean = false,
  ) : RecordAudioUiState
  
  data class Stopping(
    val message: String = "Saving recording...",
  ) : RecordAudioUiState
  
  data class Transcribing(
    val message: String = "Transcribing audio...",
  ) : RecordAudioUiState
  
  data class Analyzing(
    val message: String = "Analyzing transcript...",
  ) : RecordAudioUiState
  
  data class Success(
    val title: String,
    val summary: String,
  ) : RecordAudioUiState
  
  data class Error(
    val message: String,
  ) : RecordAudioUiState
}

sealed interface RecordAudioEvent {
  data object OnStartRecording : RecordAudioEvent
  data object OnPauseRecording : RecordAudioEvent
  data object OnResumeRecording : RecordAudioEvent
  data object OnStopRecording : RecordAudioEvent
  data object OnCancelRecording : RecordAudioEvent
  data object OnBack : RecordAudioEvent
  data object OnDismissError : RecordAudioEvent
  data object OnGetMarketInsightsClick : RecordAudioEvent
  data object OnDismissMarketInsightsDialog : RecordAudioEvent
  data class OnSubmitMarketQuery(val query: String) : RecordAudioEvent
  data class OnInsightItemClick(val insight: MarketInsights) : RecordAudioEvent
}

