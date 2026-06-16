package com.ai.note.taker.voice.recorder.master.presentation.recordaudio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.request.AnalyzeMeetingRequest
import com.ai.note.domain.model.request.MarketInsightsRequest
import com.ai.note.domain.repository.MeetingRepository
import com.ai.note.domain.usecase.TranscribeAudioUseCase
import com.ai.note.taker.voice.recorder.master.utils.AudioRecorder
import com.github.michaelbull.result.fold
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/*
 * Created by DucHH on 19/11/25
 */

@HiltViewModel
class RecordAudioScreenViewModel @Inject constructor(
  application: Application,
  private val meetingRepository: MeetingRepository,
  private val transcribeAudioUseCase: TranscribeAudioUseCase,
) : AndroidViewModel(application) {

  private val _uiState = MutableStateFlow<RecordAudioUiState>(RecordAudioUiState.Idle)
  val uiState: StateFlow<RecordAudioUiState> = _uiState.asStateFlow()

  private val _navigationEvent = MutableSharedFlow<NavigationEvent>()
  val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()

  private val audioRecorder = AudioRecorder(application)

  private var timerJob: Job? = null
  private var elapsedSeconds = 0
  private var audioFile: File? = null
  private var currentMeetingId: String? = null
  private var currentLanguageCode: String = "en"

  sealed class NavigationEvent {
    data object NavigateBack : NavigationEvent()
  }

  fun initialize(meetingId: String, languageCode: String) {
    currentMeetingId = meetingId
    currentLanguageCode = languageCode
    Timber.tag("RecordAudioVM").d("Initialized with meetingId: $meetingId, language: $languageCode")
  }

  fun onEvent(event: RecordAudioEvent) {
    when (event) {
      RecordAudioEvent.OnStartRecording -> startRecording()
      RecordAudioEvent.OnPauseRecording -> pauseRecording()
      RecordAudioEvent.OnResumeRecording -> resumeRecording()
      RecordAudioEvent.OnStopRecording -> stopRecording()
      RecordAudioEvent.OnCancelRecording -> cancelRecording()
      RecordAudioEvent.OnBack -> handleBack()
      RecordAudioEvent.OnDismissError -> dismissError()
      RecordAudioEvent.OnGetMarketInsightsClick -> showMarketInsightsDialog()
      RecordAudioEvent.OnDismissMarketInsightsDialog -> dismissMarketInsightsDialog()
      is RecordAudioEvent.OnSubmitMarketQuery -> submitMarketQuery(event.query)
      is RecordAudioEvent.OnInsightItemClick -> showInsightDetails(event.insight)
    }
  }

  private fun startRecording() {
    Timber.tag("RecordAudioVM").d("=== START RECORDING CALLED ===")
    val meetingId = currentMeetingId ?: run {
      _uiState.value = RecordAudioUiState.Error("Meeting ID not provided")
      return
    }

    Timber.tag("RecordAudioVM").d("Meeting ID: $meetingId")

    // Start audio recording
    audioFile = audioRecorder.startRecording(meetingId)
    if (audioFile == null) {
      _uiState.value = RecordAudioUiState.Error("Failed to start recording")
      return
    }

    elapsedSeconds = 0

    _uiState.value = RecordAudioUiState.Recording(
      elapsedTime = elapsedSeconds,
      isPaused = false,
    )

    Timber.tag("RecordAudioVM").d("UI State set to Recording")
    Timber.tag("RecordAudioVM").d("Audio file: ${audioFile?.absolutePath}")

    startTimer()
    Timber.tag("RecordAudioVM").d("=== RECORDING SETUP COMPLETE ===")
  }

  private fun pauseRecording() {
    val currentState = _uiState.value
    if (currentState is RecordAudioUiState.Recording && !currentState.isPaused) {
      audioRecorder.pauseRecording()
      timerJob?.cancel()

      _uiState.value = currentState.copy(isPaused = true)
      Timber.tag("RecordAudioVM").d("Recording paused")
    }
  }

  private fun resumeRecording() {
    val currentState = _uiState.value
    if (currentState is RecordAudioUiState.Recording && currentState.isPaused) {
      audioRecorder.resumeRecording()
      startTimer()

      _uiState.value = currentState.copy(isPaused = false)
      Timber.tag("RecordAudioVM").d("Recording resumed")
    }
  }

  private fun stopRecording() {
    val currentState = _uiState.value
    if (currentState !is RecordAudioUiState.Recording) return

    Timber.tag("RecordAudioVM").d("Stopping recording...")

    timerJob?.cancel()

    _uiState.value = RecordAudioUiState.Stopping()

    // Stop audio recorder and get file
    val savedFile = audioRecorder.stopRecording()
    if (savedFile == null || !savedFile.exists()) {
      _uiState.value = RecordAudioUiState.Error("Failed to save recording")
      return
    }

    Timber.tag("RecordAudioVM").d("Audio file saved: ${savedFile.absolutePath}, size: ${savedFile.length()} bytes")

    // Transcribe audio file
    transcribeAudio(savedFile)
  }

  private fun transcribeAudio(audioFile: File) {
    val meetingId = currentMeetingId ?: run {
      _uiState.value = RecordAudioUiState.Error("Meeting ID not provided")
      return
    }

    _uiState.value = RecordAudioUiState.Transcribing()

    viewModelScope.launch {
      Timber.tag("RecordAudioVM").d("Uploading audio file to transcribe API...")
      
      transcribeAudioUseCase(meetingId, audioFile).fold(
        success = { transcript ->
          Timber.tag("RecordAudioVM").d("Transcription success! Length: ${transcript.length} chars")
          
          // Delete audio file after successful transcription
          try {
            audioFile.delete()
            Timber.tag("RecordAudioVM").d("Audio file deleted")
          } catch (e: Exception) {
            Timber.tag("RecordAudioVM").w(e, "Failed to delete audio file")
          }

          // Analyze the transcript
          analyzeTranscript(transcript)
        },
        failure = { error ->
          val errorMessage = getErrorMessage(error)
          _uiState.value = RecordAudioUiState.Error("Transcription failed: $errorMessage")
          Timber.tag("RecordAudioVM").e("Transcription failed: $errorMessage")
          
          // Keep audio file for retry possibility
          Timber.tag("RecordAudioVM").d("Audio file kept for retry: ${audioFile.absolutePath}")
        },
      )
    }
  }

  private fun analyzeTranscript(transcript: String) {
    val meetingId = currentMeetingId ?: run {
      _uiState.value = RecordAudioUiState.Error("Meeting ID not provided")
      return
    }

    if (transcript.isBlank()) {
      _uiState.value = RecordAudioUiState.Error("No transcript available")
      return
    }

    _uiState.value = RecordAudioUiState.Analyzing()

    viewModelScope.launch {
      val request = AnalyzeMeetingRequest(
        transcript = transcript,
        languageCode = currentLanguageCode,
        options = null,
      )

      meetingRepository.analyzeAndSummarizeMeeting(meetingId, request).fold(
        success = { analysis ->
          _uiState.value = RecordAudioUiState.Success(
            title = analysis.analysis.title ?: "Meeting Summary",
            summary = analysis.analysis.summary ?: "No summary available",
          )
          Timber.tag("RecordAudioVM").d("Analysis completed successfully")

          // Navigate back after showing success
          viewModelScope.launch {
            delay(2000)
            _navigationEvent.emit(NavigationEvent.NavigateBack)
          }
        },
        failure = { error ->
          val errorMessage = getErrorMessage(error)
          _uiState.value = RecordAudioUiState.Error("Analysis failed: $errorMessage")
          Timber.tag("RecordAudioVM").e("Analysis failed: $errorMessage")
        },
      )
    }
  }

  private fun cancelRecording() {
    Timber.tag("RecordAudioVM").d("Cancelling recording...")
    timerJob?.cancel()
    audioRecorder.cancelRecording()

    viewModelScope.launch {
      _navigationEvent.emit(NavigationEvent.NavigateBack)
    }

    Timber.tag("RecordAudioVM").d("Recording cancelled")
  }

  private fun handleBack() {
    val currentState = _uiState.value

    if (currentState is RecordAudioUiState.Recording) {
      // If recording, show confirmation (handled by UI)
      return
    }

    viewModelScope.launch {
      _navigationEvent.emit(NavigationEvent.NavigateBack)
    }
  }

  private fun dismissError() {
    viewModelScope.launch {
      _navigationEvent.emit(NavigationEvent.NavigateBack)
    }
  }

  private fun startTimer() {
    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      while (true) {
        delay(1000)
        elapsedSeconds++

        val currentState = _uiState.value
        if (currentState is RecordAudioUiState.Recording) {
          _uiState.value = currentState.copy(elapsedTime = elapsedSeconds)
        }
      }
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
      else -> "Operation failed: ${error.message ?: "Unknown error"}"
    }
  }

  private fun showMarketInsightsDialog() {
    val currentState = _uiState.value
    if (currentState is RecordAudioUiState.Recording) {
      _uiState.value = currentState.copy(
        showMarketInsightsDialog = true,
        marketInsights = null
      )
    }
  }

  private fun dismissMarketInsightsDialog() {
    val currentState = _uiState.value
    if (currentState is RecordAudioUiState.Recording) {
      _uiState.value = currentState.copy(showMarketInsightsDialog = false)
    }
  }

  private fun submitMarketQuery(query: String) {
    val meetingId = currentMeetingId ?: run {
      Timber.tag("RecordAudioVM").e("Meeting ID not available for market insights")
      return
    }

    viewModelScope.launch {
      val currentState = _uiState.value
      if (currentState is RecordAudioUiState.Recording) {
        if (query.isBlank()) {
          Timber.tag("RecordAudioVM").w("Empty market query")
          return@launch
        }

        Timber.tag("RecordAudioVM").d("Submit market query: $query")
        _uiState.value = currentState.copy(marketInsightsLoading = true)

        meetingRepository.getMarketInsights(
          meetingId = meetingId,
          request = MarketInsightsRequest(query = query)
        ).fold(
          success = { insights ->
            Timber.tag("RecordAudioVM").d("Market insights success: $insights")
            val updatedList = currentState.insightsList + insights
            _uiState.value = currentState.copy(
              insightsList = updatedList,
              marketInsightsLoading = false,
              showMarketInsightsDialog = false // Don't show dialog immediately
            )
          },
          failure = { error ->
            Timber.tag("RecordAudioVM").e(error, "Get market insights failed")
            _uiState.value = currentState.copy(marketInsightsLoading = false)
            // Could emit error through SharedFlow if needed
          }
        )
      }
    }
  }

  private fun showInsightDetails(insight: com.ai.note.domain.model.MarketInsights) {
    val currentState = _uiState.value
    if (currentState is RecordAudioUiState.Recording) {
      _uiState.value = currentState.copy(
        showMarketInsightsDialog = true,
        marketInsights = insight
      )
    }
  }

  override fun onCleared() {
    super.onCleared()
    Timber.tag("RecordAudioVM").d("ViewModel cleared, cleaning up...")
    timerJob?.cancel()
    audioRecorder.cancelRecording()
  }
}

