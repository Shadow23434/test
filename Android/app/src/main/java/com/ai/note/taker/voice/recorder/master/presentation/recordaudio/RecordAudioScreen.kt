package com.ai.note.taker.voice.recorder.master.presentation.recordaudio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ai.note.taker.voice.recorder.master.presentation.meetingdetail.components.MarketInsightsDialog
import com.ai.note.taker.voice.recorder.master.utils.RequestAudioPermissions
import com.ai.note.taker.voice.recorder.master.presentation.theme.LightGrayBackground
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * Created by DucHH on 18/11/25
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordAudioScreen(
  meetingId: String,
  languageCode: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: RecordAudioScreenViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsState()
  var showCancelDialog by rememberSaveable { mutableStateOf(false) }
  var permissionsGranted by rememberSaveable { mutableStateOf(false) }

  if (!permissionsGranted) {
    RequestAudioPermissions(
      onPermissionsGranted = {
        permissionsGranted = true
      },
      onPermissionsDenied = {
        onBack()
      },
    )
    return
  }

  LaunchedEffect(meetingId, languageCode) {
    viewModel.initialize(meetingId, languageCode)
    viewModel.onEvent(RecordAudioEvent.OnStartRecording)
  }

  LaunchedEffect(Unit) {
    viewModel.navigationEvent.collect { event ->
      when (event) {
        RecordAudioScreenViewModel.NavigationEvent.NavigateBack -> onBack()
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      if (uiState is RecordAudioUiState.Recording) {
        viewModel.onEvent(RecordAudioEvent.OnCancelRecording)
      }
    }
  }

  // val statusBarPadding = WindowInsets.statusBars.asPaddingValues() // Removed

  val currentDate = remember {
    SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date())
  }

  val languageDisplay = when (languageCode) {
    "vi" -> "VI" to "🇻🇳"
    "en" -> "EN" to "🇺🇸"
    else -> "EN" to "🇺🇸"
  }

  if (showCancelDialog) {
    AlertDialog(
      onDismissRequest = { showCancelDialog = false },
      title = { Text("Cancel Recording?") },
      text = { Text("Are you sure you want to cancel this recording? All data will be lost.") },
      confirmButton = {
        TextButton(
          onClick = {
            showCancelDialog = false
            viewModel.onEvent(RecordAudioEvent.OnCancelRecording)
          },
        ) {
          Text("Yes, Cancel")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCancelDialog = false }) {
          Text("Continue Recording")
        }
      },
    )
  }

  when (uiState) {
    is RecordAudioUiState.Idle -> {
      LoadingScreen(languageDisplay)
    }

    is RecordAudioUiState.Recording -> {
      RecordingScreen(
        uiState = uiState as RecordAudioUiState.Recording,
        currentDate = currentDate,
        languageDisplay = languageDisplay,
        onBack = {
          showCancelDialog = true
        },
        onPauseResume = {
          if ((uiState as RecordAudioUiState.Recording).isPaused) {
            viewModel.onEvent(RecordAudioEvent.OnResumeRecording)
          } else {
            viewModel.onEvent(RecordAudioEvent.OnPauseRecording)
          }
        },
        onStop = {
          viewModel.onEvent(RecordAudioEvent.OnStopRecording)
        },
        onCancel = {
          showCancelDialog = true
        },
        onGetMarketInsights = {
          viewModel.onEvent(RecordAudioEvent.OnGetMarketInsightsClick)
        },
        onInsightClick = { insight ->
          viewModel.onEvent(RecordAudioEvent.OnInsightItemClick(insight))
        },
        onEvent = viewModel::onEvent,
      )
    }

    is RecordAudioUiState.Stopping -> {
      ProcessingScreen(languageDisplay, "Saving recording...")
    }

    is RecordAudioUiState.Transcribing -> {
      ProcessingScreen(languageDisplay, "Transcribing audio...")
    }

    is RecordAudioUiState.Analyzing -> {
      ProcessingScreen(languageDisplay, "Analyzing transcript...")
    }

    is RecordAudioUiState.Success -> {
      SuccessScreen(
        uiState = uiState as RecordAudioUiState.Success,
        languageDisplay = languageDisplay,
        onBack = onBack,
      )
    }

    is RecordAudioUiState.Error -> {
      ErrorScreen(
        error = (uiState as RecordAudioUiState.Error).message,
        onDismiss = {
          viewModel.onEvent(RecordAudioEvent.OnDismissError)
        },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoadingScreen(
  languageDisplay: Pair<String, String>,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFFF5F5F5)),
  ) {
    TopAppBar(
      title = {},
      actions = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(end = 16.dp),
        ) {
          Text(
            text = languageDisplay.first,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = FontWeight.SemiBold,
            ),
            color = Color.Black,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = languageDisplay.second,
            style = MaterialTheme.typography.bodyLarge,
          )
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = Color(0xFFF5F5F5),
      ),
    )

    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center,
    ) {
      CircularProgressIndicator()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordingScreen(
  uiState: RecordAudioUiState.Recording,
  currentDate: String,
  languageDisplay: Pair<String, String>,
  onBack: () -> Unit,
  onPauseResume: () -> Unit,
  onStop: () -> Unit,
  onCancel: () -> Unit,
  onGetMarketInsights: () -> Unit,
  onInsightClick: (com.ai.note.domain.model.MarketInsights) -> Unit,
  onEvent: (RecordAudioEvent) -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(LightGrayBackground),
  ) {
    TopAppBar(
      title = {},
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = Color.Black,
          )
        }
      },
      actions = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(end = 16.dp),
        ) {
          Text(
            text = languageDisplay.first,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = FontWeight.SemiBold,
            ),
            color = Color.Black,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = languageDisplay.second,
            style = MaterialTheme.typography.bodyLarge,
          )
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = LightGrayBackground,
      ),
    )

    Column(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 16.dp),
    ) {
      Text(
        text = "New Recording",
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 24.sp,
        ),
        color = Color.Black,
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = currentDate,
        style = MaterialTheme.typography.bodyMedium,
        color = Color.Gray,
      )

      Spacer(modifier = Modifier.height(32.dp))

      // Recording indicator
      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
          // Pulsing record indicator
          Box(
            modifier = Modifier
              .size(120.dp)
              .clip(CircleShape)
              .background(Color.Red.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Color.Red.copy(alpha = 0.3f)),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(Color.Red),
              )
            }
          }

//          Text(
//            text = if (isPaused) "Recording Paused" else "Recording in progress...",
//            style = MaterialTheme.typography.titleMedium.copy(
//              fontWeight = FontWeight.Medium,
//            ),
//            color = if (isPaused) Color.Gray else Color.Black,
//          )

          Text(
            text = "Audio will be transcribed after recording",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center,
          )
        }
      }

      // Insights List
      if (uiState.insightsList.isNotEmpty()) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
          text = "Market Insights (${uiState.insightsList.size})",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = Color.Black,
          modifier = Modifier.align(Alignment.Start)
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        androidx.compose.foundation.lazy.LazyColumn(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(horizontal = 4.dp)
        ) {
          items(uiState.insightsList) { insight ->
            Card(
              onClick = { onInsightClick(insight) },
              colors = CardDefaults.cardColors(containerColor = Color.White),
              elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Text(
                  text = insight.query,
                  style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                  ),
                  color = Color.Black,
                  maxLines = 2,
                  overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Tap to view details",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.Gray
                )
              }
            }
          }
        }
      } else {
        Spacer(modifier = Modifier.weight(1f))
      }

    }

    RecordingControls(
      elapsedTime = uiState.elapsedTime,
      isPaused = uiState.isPaused,
      onPauseResume = onPauseResume,
      onStop = onStop,
      onCancel = onCancel,
      onGetMarketInsights = onGetMarketInsights,
    )
  }

  // Market Insights Dialog
  if (uiState.showMarketInsightsDialog) {
    MarketInsightsDialog(
      isLoading = uiState.marketInsightsLoading,
      marketInsights = uiState.marketInsights,
      onDismiss = { onEvent(RecordAudioEvent.OnDismissMarketInsightsDialog) },
      onSubmit = { query -> onEvent(RecordAudioEvent.OnSubmitMarketQuery(query)) }
    )
  }
}

@Composable
private fun RecordingControls(
  elapsedTime: Int,
  isPaused: Boolean,
  onPauseResume: () -> Unit,
  onStop: () -> Unit,
  onCancel: () -> Unit,
  onGetMarketInsights: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Market Insights Button
    TextButton(
      onClick = onGetMarketInsights,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        text = "Get Market Insights",
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = FontWeight.SemiBold
        ),
        color = Color(0xFF3B82F6)
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Card(
      shape = RoundedCornerShape(32.dp),
      colors = CardDefaults.cardColors(
        containerColor = Color.White,
      ),
      elevation = CardDefaults.cardElevation(
        defaultElevation = 8.dp,
      ),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
        ) {
          WaveformIcon(isAnimating = !isPaused)

          Spacer(modifier = Modifier.width(12.dp))

          Text(
            text = formatTime(elapsedTime),
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = FontWeight.Medium,
            ),
            color = Color.Black,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onCancel,
            modifier = Modifier.size(40.dp),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Cancel",
              tint = Color.Black,
            )
          }

          Surface(
            onClick = onStop,
            shape = CircleShape,
            color = Color.Red,
            modifier = Modifier.size(56.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.fillMaxSize(),
            ) {
              Box(
                modifier = Modifier
                  .size(20.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(Color.White),
              )
            }
          }

          IconButton(
            onClick = onPauseResume,
            modifier = Modifier.size(40.dp),
          ) {
            Icon(
              imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
              contentDescription = if (isPaused) "Resume" else "Pause",
              tint = Color.Black,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Default.Pause,
        contentDescription = null,
        tint = Color.Gray,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = "Audio will be transcribed using Whisper API",
        style = MaterialTheme.typography.bodySmall,
        color = Color.Gray,
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Box(
      modifier = Modifier
        .width(120.dp)
        .height(4.dp)
        .clip(RoundedCornerShape(2.dp))
        .background(Color.LightGray),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProcessingScreen(
  languageDisplay: Pair<String, String>,
  message: String,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(LightGrayBackground),
  ) {
    TopAppBar(
      title = {},
      actions = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(end = 16.dp),
        ) {
          Text(
            text = languageDisplay.first,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = FontWeight.SemiBold,
            ),
            color = Color.Black,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = languageDisplay.second,
            style = MaterialTheme.typography.bodyLarge,
          )
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = LightGrayBackground,
      ),
    )

    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        CircularProgressIndicator()
        Text(
          text = message,
          style = MaterialTheme.typography.titleMedium,
          color = Color.Gray,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuccessScreen(
  uiState: RecordAudioUiState.Success,
  languageDisplay: Pair<String, String>,
  onBack: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(LightGrayBackground),
  ) {
    TopAppBar(
      title = {},
      actions = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(end = 16.dp),
        ) {
          Text(
            text = languageDisplay.first,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = FontWeight.SemiBold,
            ),
            color = Color.Black,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = languageDisplay.second,
            style = MaterialTheme.typography.bodyLarge,
          )
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = LightGrayBackground,
      ),
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Default.Check,
        contentDescription = "Success",
        tint = Color(0xFF4CAF50),
        modifier = Modifier.size(80.dp),
      )

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = "Recording Analyzed!",
        style = MaterialTheme.typography.headlineMedium.copy(
          fontWeight = FontWeight.Bold,
        ),
        color = Color.Black,
      )

      Spacer(modifier = Modifier.height(16.dp))

      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
          containerColor = Color.White,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
        ) {
          Text(
            text = uiState.title,
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
            ),
            color = Color.Black,
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = uiState.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ErrorScreen(
  error: String,
  onDismiss: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(LightGrayBackground),
  ) {
    TopAppBar(
      title = {},
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = LightGrayBackground,
      ),
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Default.Close,
        contentDescription = "Error",
        tint = Color.Red,
        modifier = Modifier.size(80.dp),
      )

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = "Error",
        style = MaterialTheme.typography.headlineMedium.copy(
          fontWeight = FontWeight.Bold,
        ),
        color = Color.Black,
      )

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = error,
        style = MaterialTheme.typography.bodyLarge,
        color = Color.Gray,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(32.dp))

      TextButton(onClick = onDismiss) {
        Text("Go Back")
      }
    }
  }
}



@Composable
fun WaveformIcon(
  modifier: Modifier = Modifier,
  isAnimating: Boolean = true,
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(2.dp),
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    repeat(5) { index ->
      val heights = if (isAnimating) {
        listOf(12.dp, 20.dp, 16.dp, 24.dp, 14.dp)
      } else {
        listOf(4.dp, 4.dp, 4.dp, 4.dp, 4.dp)
      }
      Box(
        modifier = Modifier
          .width(3.dp)
          .height(heights[index])
          .clip(RoundedCornerShape(1.5.dp))
          .background(Color.Black),
      )
    }
  }
}

fun formatTime(seconds: Int): String {
  val mins = seconds / 60
  val secs = seconds % 60
  return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
}
