package com.ai.note.taker.voice.recorder.master.utils

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import timber.log.Timber

/*
 * Created by DucHH on 19/11/25
 */

class AudioRecorder(private val context: Context) {
  
  private var mediaRecorder: MediaRecorder? = null
  private var outputFile: File? = null
  private var isRecording = false
  
  fun startRecording(meetingId: String): File? {
    return try {
      val audioDir = File(context.getExternalFilesDir(null), "recordings")
      if (!audioDir.exists()) {
        audioDir.mkdirs()
      }
      
      val timestamp = System.currentTimeMillis()
      outputFile = File(audioDir, "recording_${meetingId}_$timestamp.m4a")
      
      mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
      } else {
        @Suppress("DEPRECATION")
        MediaRecorder()
      }.apply {
        setAudioSource(MediaRecorder.AudioSource.MIC)
        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        setAudioEncodingBitRate(128000)
        setAudioSamplingRate(44100)
        setOutputFile(outputFile?.absolutePath)
        prepare()
        start()
      }
      
      isRecording = true
      Timber.tag("AudioRecorder").d("Recording started: ${outputFile?.absolutePath}")
      outputFile
    } catch (e: Exception) {
      Timber.tag("AudioRecorder").e(e, "Failed to start recording")
      null
    }
  }
  
  fun pauseRecording() {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isRecording) {
        mediaRecorder?.pause()
        Timber.tag("AudioRecorder").d("Recording paused")
      }
    } catch (e: Exception) {
      Timber.tag("AudioRecorder").e(e, "Failed to pause recording")
    }
  }
  
  fun resumeRecording() {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isRecording) {
        mediaRecorder?.resume()
        Timber.tag("AudioRecorder").d("Recording resumed")
      }
    } catch (e: Exception) {
      Timber.tag("AudioRecorder").e(e, "Failed to resume recording")
    }
  }
  
  fun stopRecording(): File? {
    return try {
      if (isRecording) {
        mediaRecorder?.apply {
          stop()
          release()
        }
        isRecording = false
        Timber.tag("AudioRecorder").d("Recording stopped: ${outputFile?.absolutePath}")
        outputFile
      } else {
        null
      }
    } catch (e: Exception) {
      Timber.tag("AudioRecorder").e(e, "Failed to stop recording")
      null
    } finally {
      mediaRecorder = null
    }
  }
  
  fun cancelRecording() {
    try {
      if (isRecording) {
        mediaRecorder?.apply {
          stop()
          release()
        }
        isRecording = false
        outputFile?.delete()
        Timber.tag("AudioRecorder").d("Recording cancelled")
      }
    } catch (e: Exception) {
      Timber.tag("AudioRecorder").e(e, "Failed to cancel recording")
    } finally {
      mediaRecorder = null
      outputFile = null
    }
  }
  
  fun isCurrentlyRecording(): Boolean = isRecording
}

