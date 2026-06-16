package com.ai.note.taker.voice.recorder.master.utils

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import timber.log.Timber
import java.util.Locale

/*
 * Created by DucHH on 19/11/25
 */

sealed class SpeechRecognitionState {
  data object Idle : SpeechRecognitionState()
  data object Listening : SpeechRecognitionState()
  data class Result(val text: String) : SpeechRecognitionState()
  data class PartialResult(val text: String) : SpeechRecognitionState()
  data class Error(val message: String) : SpeechRecognitionState()
}

class SpeechRecognitionManager(
  private val context: Context,
) {
  
  private var speechRecognizer: SpeechRecognizer? = null
  private var isListening = false
  
  fun startListening(languageCode: String): Flow<SpeechRecognitionState> = callbackFlow {
    Timber.tag("SpeechRecognition").d("startListening called with language: $languageCode")
    
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
      val errorMsg = "Speech recognition not available on this device"
      Timber.tag("SpeechRecognition").e(errorMsg)
      trySend(SpeechRecognitionState.Error(errorMsg))
      close()
      return@callbackFlow
    }
    
    Timber.tag("SpeechRecognition").d("Speech recognition is available, creating recognizer")
    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
      setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
          Timber.tag("SpeechRecognition").d("Ready for speech")
          trySend(SpeechRecognitionState.Listening)
        }
        
        override fun onBeginningOfSpeech() {
          Timber.tag("SpeechRecognition").d("Beginning of speech")
        }
        
        override fun onRmsChanged(rmsdB: Float) {
          // Audio level changed
        }
        
        override fun onBufferReceived(buffer: ByteArray?) {
          // Buffer received
        }
        
        override fun onEndOfSpeech() {
          Timber.tag("SpeechRecognition").d("End of speech")
          // Restart listening for continuous recognition
          if (isListening) {
            restartListening(languageCode)
          }
        }
        
        override fun onError(error: Int) {
          val errorMessage = when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
            SpeechRecognizer.ERROR_CLIENT -> "Client error"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
            SpeechRecognizer.ERROR_NETWORK -> "Network error"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
            SpeechRecognizer.ERROR_NO_MATCH -> "No match"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
            SpeechRecognizer.ERROR_SERVER -> "Server error"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timeout"
            else -> "Unknown error: $error"
          }
          
          Timber.tag("SpeechRecognition").e("Error: $errorMessage")
          
          // Restart listening if it's a timeout or no match (common during pauses)
          if (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT || 
            error == SpeechRecognizer.ERROR_NO_MATCH) {
            if (isListening) {
              restartListening(languageCode)
            }
          } else {
            trySend(SpeechRecognitionState.Error(errorMessage))
          }
        }
        
        override fun onResults(results: Bundle?) {
          val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
          Timber.tag("SpeechRecognition").d("onResults - matches: $matches")
          val text = matches?.firstOrNull() ?: ""
          
          if (text.isNotBlank()) {
            Timber.tag("SpeechRecognition").d("✅✅ Final Result: $text")
            trySend(SpeechRecognitionState.Result(text))
          } else {
            Timber.tag("SpeechRecognition").d("Final result is blank")
          }
          
          // Continue listening
          if (isListening) {
            Timber.tag("SpeechRecognition").d("Restarting listening...")
            restartListening(languageCode)
          }
        }
        
        override fun onPartialResults(partialResults: Bundle?) {
          val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
          Timber.tag("SpeechRecognition").d("onPartialResults - matches: $matches")
          val text = matches?.firstOrNull() ?: ""
          
          if (text.isNotBlank()) {
            Timber.tag("SpeechRecognition").d("✅ Partial result: $text")
            trySend(SpeechRecognitionState.PartialResult(text))
          } else {
            Timber.tag("SpeechRecognition").d("Partial result is blank")
          }
        }
        
        override fun onEvent(eventType: Int, params: Bundle?) {
          // Event occurred
        }
      })
      
      val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 10000)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1000)
      }
      
      isListening = true
      startListening(intent)
    }
    
    awaitClose {
      stopListening()
    }
  }
  
  private fun restartListening(languageCode: String) {
    try {
      val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 10000)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1000)
      }
      
      speechRecognizer?.startListening(intent)
    } catch (e: Exception) {
      Timber.tag("SpeechRecognition").e(e, "Failed to restart listening")
    }
  }
  
  fun stopListening() {
    isListening = false
    try {
      speechRecognizer?.stopListening()
      speechRecognizer?.destroy()
      speechRecognizer = null
      Timber.tag("SpeechRecognition").d("Stopped listening")
    } catch (e: Exception) {
      Timber.tag("SpeechRecognition").e(e, "Failed to stop listening")
    }
  }
}

