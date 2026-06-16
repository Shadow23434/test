package com.ai.note.taker.voice.recorder.master.presentation.meetingdetail

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/*
 * Created by DucHH on 18/11/25
 */

@Composable
fun MeetingDetailScreen(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: MeetingDetailScreenViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  // Observe delete success and navigate back
  LaunchedEffect(viewModel.deleteSuccess) {
    viewModel.deleteSuccess.collect { success ->
      if (success) {
        Toast.makeText(context, "Meeting deleted successfully", Toast.LENGTH_SHORT).show()
        onBack()
      }
    }
  }

  // Observe update success
  LaunchedEffect(viewModel.updateSuccess) {
    viewModel.updateSuccess.collect { success ->
      if (success) {
        Toast.makeText(context, "Meeting updated successfully", Toast.LENGTH_SHORT).show()
      }
    }
  }

  // Observe error messages
  LaunchedEffect(viewModel.errorMessage) {
    viewModel.errorMessage.collect { message ->
      Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
  }

  MeetingDetailScreenContent(
    uiState = uiState,
    onEvent = { event ->
      if (event is MeetingDetailEvent.OnCopyClick) {
        // Handle copy action here
        if (uiState is MeetingDetailUiState.Success) {
          val state = uiState as MeetingDetailUiState.Success
          val textToCopy = buildString {
            append("Title: ${state.meeting.title ?: "Untitled"}\n\n")
            if (!state.summary.isNullOrBlank()) {
              append("Summary:\n${state.summary}\n\n")
            }
            if (!state.transcript.isNullOrBlank()) {
              append("Transcript:\n${state.transcript}")
            }
          }

          val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
          val clip = ClipData.newPlainText("Meeting Details", textToCopy)
          clipboard.setPrimaryClip(clip)

          Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }
      } else {
        viewModel.onEvent(event)
      }
    },
    onBack = onBack,
    modifier = modifier,
  )
}

