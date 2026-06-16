package com.ai.note.taker.voice.recorder.master.presentation.meetingdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ai.note.taker.voice.recorder.master.presentation.theme.GoldStar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * Created by DucHH on 18/11/25
 */

@Composable
fun MeetingDetailScreenContent(
  uiState: MeetingDetailUiState,
  onEvent: (MeetingDetailEvent) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // val statusBarPadding = WindowInsets.statusBars.asPaddingValues() // Removed

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White),
  ) {
    when (uiState) {
      is MeetingDetailUiState.Loading -> {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      }
      is MeetingDetailUiState.Success -> {
        MeetingDetailContent(
          uiState = uiState,
          onEvent = onEvent,
          onBack = onBack,
          // statusBarPadding = statusBarPadding, // Removed
        )
      }
      is MeetingDetailUiState.Error -> {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = uiState.message,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Red,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingDetailContent(
  uiState: MeetingDetailUiState.Success,
  onEvent: (MeetingDetailEvent) -> Unit,
  onBack: () -> Unit,
  // statusBarPadding: PaddingValues, // Removed
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs = listOf("Summary", "Transcript")

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFFF5F5F5)),
  ) {
    Column(
      modifier = Modifier
        .background(Color.White),
        // .padding(top = statusBarPadding.calculateTopPadding()), // Removed
    ) {
      MeetingDetailHeader(
        onBack = onBack,
        onCopy = { onEvent(MeetingDetailEvent.OnCopyClick) },
        onMenu = { onEvent(MeetingDetailEvent.OnMenuClick) },
        showMenu = uiState.showMenu,
        onUpdateMeeting = { onEvent(MeetingDetailEvent.OnUpdateMeetingClick) },
        onDeleteMeeting = { onEvent(MeetingDetailEvent.OnDeleteMeetingClick) },
      )
      MeetingDetailInfo(
        title = uiState.meeting.title ?: "Untitled",
        date = formatMeetingDate(uiState.meeting.createdAt),
      )
      TabRowSection(
        tabs = tabs,
        selectedTab = selectedTab,
        onTabSelected = { selectedTab = it },
      )
    }

    when (selectedTab) {
      0 -> SummaryTab(
        summary = uiState.summary,
        onEvent = onEvent,
      )
      1 -> TranscriptTab(
        transcript = uiState.transcript,
        isPlaying = uiState.isPlaying,
        currentPosition = uiState.currentPosition,
        playbackSpeed = uiState.playbackSpeed,
        onEvent = onEvent,
      )
    }
  }

  // Update Meeting Bottom Sheet
  if (uiState.showUpdateSheet) {
    UpdateMeetingBottomSheet(
      currentTitle = uiState.meeting.title ?: "",
      currentDescription = uiState.meeting.description ?: "",
      onDismiss = { onEvent(MeetingDetailEvent.OnDismissUpdateSheet) },
      onConfirm = { title, description ->
        onEvent(MeetingDetailEvent.OnConfirmUpdate(title, description))
      },
    )
  }

  // Delete Meeting Bottom Sheet
  if (uiState.showDeleteSheet) {
    DeleteMeetingBottomSheet(
      meetingTitle = uiState.meeting.title ?: "this meeting",
      onDismiss = { onEvent(MeetingDetailEvent.OnDismissDeleteSheet) },
      onConfirm = { onEvent(MeetingDetailEvent.OnConfirmDelete) },
    )
  }
}

@Composable
fun MeetingDetailHeader(
  onBack: () -> Unit,
  onCopy: () -> Unit,
  onMenu: () -> Unit,
  showMenu: Boolean,
  onUpdateMeeting: () -> Unit,
  onDeleteMeeting: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 8.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(onClick = onBack) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = "Back",
        tint = Color.Black,
      )
    }
    Row {
      IconButton(onClick = onCopy) {
        Icon(
          imageVector = Icons.Default.ContentCopy,
          contentDescription = "Copy",
          tint = Color.Black,
        )
      }
      Box {
        IconButton(onClick = onMenu) {
          Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "Menu",
            tint = Color.Black,
          )
        }
        DropdownMenu(
          expanded = showMenu,
          onDismissRequest = onMenu,
        ) {
          DropdownMenuItem(
            text = { Text("Update Meeting") },
            onClick = {
              onUpdateMeeting()
              onMenu()
            },
          )
          DropdownMenuItem(
            text = { Text("Delete Meeting") },
            onClick = {
              onDeleteMeeting()
              onMenu()
            },
          )
        }
      }
    }
  }
}

@Composable
fun MeetingDetailInfo(
  title: String,
  date: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp)
      .padding(bottom = 16.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
      ),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = date,
      style = MaterialTheme.typography.bodyMedium.copy(
        color = Color.Gray,
      ),
    )
  }
}

@Composable
fun TabRowSection(
  tabs: List<String>,
  selectedTab: Int,
  onTabSelected: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  TabRow(
    selectedTabIndex = selectedTab,
    modifier = modifier.fillMaxWidth(),
    containerColor = Color.White,
    contentColor = Color(0xFF3B82F6),
    indicator = { tabPositions ->
      TabRowDefaults.SecondaryIndicator(
        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
        color = Color(0xFF3B82F6),
      )
    },
  ) {
    tabs.forEachIndexed { index, title ->
      Tab(
        selected = selectedTab == index,
        onClick = { onTabSelected(index) },
        text = {
          Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
              fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Normal,
            ),
          )
        },
        selectedContentColor = Color(0xFF3B82F6),
        unselectedContentColor = Color.Gray,
      )
    }
  }
}

@Composable
fun SummaryTab(
  summary: String?,
  onEvent: (MeetingDetailEvent) -> Unit,
  modifier: Modifier = Modifier,
) {
  var isOverviewExpanded by remember { mutableStateOf(true) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
  ) {
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(
        containerColor = Color.White,
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable {
              isOverviewExpanded = !isOverviewExpanded
              onEvent(MeetingDetailEvent.OnExpandOverview)
            }
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Overview",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
              ),
            )
          }
          Icon(
            imageVector = if (isOverviewExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = Color.Gray,
          )
        }
        if (isOverviewExpanded) {
          Text(
            text = summary ?: "No summary available",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          )
        }
      }
    }
  }
}

@Composable
fun TranscriptTab(
  transcript: String?,
  isPlaying: Boolean,
  currentPosition: Long,
  playbackSpeed: Float,
  onEvent: (MeetingDetailEvent) -> Unit,
  modifier: Modifier = Modifier,
) {
  var isTranscriptExpanded by remember { mutableStateOf(true) }

  Box(
    modifier = modifier.fillMaxSize(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
    ) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
          containerColor = Color.White,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                isTranscriptExpanded = !isTranscriptExpanded
              }
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "Transcript",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.SemiBold,
                ),
              )
            }
            Icon(
              imageVector = if (isTranscriptExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
              contentDescription = null,
              tint = Color.Gray,
            )
          }
          if (isTranscriptExpanded) {
            Text(
              text = transcript ?: "No transcript available",
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun AIChatTab(
  onEvent: (MeetingDetailEvent) -> Unit,
  modifier: Modifier = Modifier,
) {
  var messageText by remember { mutableStateOf("") }

  Box(
    modifier = modifier.fillMaxSize(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = null,
          tint = Color(0xFF3B82F6),
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Auto CEO",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
          ),
        )
        Text(
          text = " - your Auto CEO help you for all meeting:",
          style = MaterialTheme.typography.bodyMedium,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Column {
        Text(
          text = "• Find tasks, decisions, and key points.",
          style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "• Chat directly in any transcript.",
          style = MaterialTheme.typography.bodyMedium,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "⭐",
          fontSize = 16.sp,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Let's start with ",
          style = MaterialTheme.typography.bodyMedium,
        )
        Text(
          text = "Auto CEO",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = Color(0xFF3B82F6),
            fontWeight = FontWeight.SemiBold,
          ),
        )
      }

      Spacer(modifier = Modifier.height(100.dp))
    }

    Card(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .padding(16.dp),
      colors = CardDefaults.cardColors(
        containerColor = Color(0xFFF5F5F5),
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextField(
          value = messageText,
          onValueChange = { messageText = it },
          placeholder = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("Ask Auto CEO AI or tap ")
              Text("↑")
            }
          },
          modifier = Modifier.weight(1f),
          colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
          ),
        )
        IconButton(
          onClick = {
            if (messageText.isNotBlank()) {
              onEvent(MeetingDetailEvent.OnSendMessage(messageText))
              messageText = ""
            }
          },
          modifier = Modifier
            .size(40.dp)
            .background(Color.Gray, CircleShape),
        ) {
          Text(
            text = "↑",
            color = Color.White,
            fontSize = 20.sp,
          )
        }
      }
    }
  }
}

@Composable
fun RatingCard(
  title: String,
  onRate: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedRating by remember { mutableIntStateOf(0) }

  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(
      containerColor = Color.White,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.SemiBold,
        ),
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Help us improve Auto CEO",
        style = MaterialTheme.typography.bodySmall.copy(
          color = Color.Gray,
        ),
      )
      Spacer(modifier = Modifier.height(16.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        repeat(5) { index ->
          StarRating(
            selected = index < selectedRating,
            onClick = {
              selectedRating = index + 1
              onRate(index + 1)
            },
          )
        }
      }
    }
  }
}

@Composable
fun StarRating(
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Icon(
    imageVector = if (selected) Icons.Default.Add else Icons.Default.Add,
    contentDescription = null,
    tint = if (selected) GoldStar else Color.LightGray,
    modifier = modifier
      .size(40.dp)
      .clickable(onClick = onClick)
      .border(1.dp, Color.Gray, CircleShape)
      .padding(8.dp),
  )
}

@Composable
fun AudioPlayer(
  isPlaying: Boolean,
  currentPosition: Long,
  duration: Long,
  playbackSpeed: Float,
  onPlayPause: () -> Unit,
  onRewind: () -> Unit,
  onForward: () -> Unit,
  onSpeedChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(
      containerColor = Color.White,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = formatTime(currentPosition),
          style = MaterialTheme.typography.bodySmall,
        )
        Text(
          text = formatTime(duration),
          style = MaterialTheme.typography.bodySmall,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.clickable { onSpeedChange(if (playbackSpeed >= 2f) 1f else playbackSpeed + 0.5f) },
        ) {
          Text(
            text = "${playbackSpeed}x",
            style = MaterialTheme.typography.bodyMedium.copy(
              fontWeight = FontWeight.SemiBold,
            ),
          )
        }

        IconButton(onClick = onRewind) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .border(1.dp, Color.Gray, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "5",
              fontSize = 12.sp,
              textAlign = TextAlign.Center,
            )
          }
        }

        IconButton(
          onClick = onPlayPause,
          modifier = Modifier.size(64.dp),
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Color.Black, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = if (isPlaying) "Pause" else "Play",
              tint = Color.White,
              modifier = Modifier.size(32.dp),
            )
          }
        }

        IconButton(onClick = onForward) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .border(1.dp, Color.Gray, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "5",
              fontSize = 12.sp,
              textAlign = TextAlign.Center,
            )
          }
        }

        Icon(
          imageVector = Icons.Default.ArrowDropDown,
          contentDescription = "More options",
          modifier = Modifier.size(24.dp),
        )
      }
    }
  }
}

fun formatMeetingDate(dateString: String): String {
  return try {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
    val date = inputFormat.parse(dateString) ?: Date()
    // Add 7 hours for Vietnam timezone (UTC+7)
    val vietnamDate = Date(date.time + 7 * 60 * 60 * 1000)
    val outputFormat = SimpleDateFormat("MMM dd - hh:mm a", Locale.getDefault())
    outputFormat.format(vietnamDate)
  } catch (e: Exception) {
    dateString
  }
}

fun formatDuration(millis: Long): String {
  val seconds = millis / 1000
  val minutes = seconds / 60
  val remainingSeconds = seconds % 60
  return if (minutes > 0) {
    "${minutes}:${remainingSeconds.toString().padStart(2, '0')}"
  } else {
    "00:${remainingSeconds.toString().padStart(2, '0')}"
  }
}

fun formatTime(millis: Long): String {
  val seconds = millis / 1000
  val minutes = seconds / 60
  val remainingSeconds = seconds % 60
  return "${minutes.toString().padStart(2, '0')}:${remainingSeconds.toString().padStart(2, '0')}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateMeetingBottomSheet(
  currentTitle: String,
  currentDescription: String,
  onDismiss: () -> Unit,
  onConfirm: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var title by remember { mutableStateOf(currentTitle) }
  var description by remember { mutableStateOf(currentDescription) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = Color.White,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
        .padding(top = 24.dp),
    ) {
      Text(
        text = "Update Meeting",
        style = MaterialTheme.typography.headlineSmall.copy(
          fontWeight = FontWeight.Bold,
        ),
        modifier = Modifier.padding(bottom = 24.dp),
      )

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Title") },
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = Color(0xFF3B82F6),
          focusedLabelColor = Color(0xFF3B82F6),
        ),
        shape = RoundedCornerShape(12.dp),
      )

      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text("Description") },
        modifier = Modifier
          .fillMaxWidth()
          .height(150.dp)
          .padding(bottom = 16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = Color(0xFF3B82F6),
          focusedLabelColor = Color(0xFF3B82F6),
        ),
        shape = RoundedCornerShape(12.dp),
        maxLines = 5,
      )

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .height(50.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = Color.LightGray,
            contentColor = Color.Black,
          ),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("Cancel")
        }

        Button(
          onClick = {
            onConfirm(title, description)
          },
          modifier = Modifier
            .weight(1f)
            .height(50.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF3B82F6),
          ),
          shape = RoundedCornerShape(12.dp),
          enabled = title.isNotBlank(),
        ) {
          Text("Update")
        }
      }

      Spacer(modifier = Modifier.height(80.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteMeetingBottomSheet(
  meetingTitle: String,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
  modifier: Modifier = Modifier,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = Color.White,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
        .padding(top = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = "Delete Meeting",
        style = MaterialTheme.typography.headlineSmall.copy(
          fontWeight = FontWeight.Bold,
          color = Color.Red,
        ),
        modifier = Modifier.padding(bottom = 16.dp),
      )

      Text(
        text = "Are you sure you want to delete \"$meetingTitle\"?",
        style = MaterialTheme.typography.bodyLarge.copy(
          textAlign = TextAlign.Center,
          color = Color.Gray,
        ),
        modifier = Modifier.padding(bottom = 8.dp),
      )

      Text(
        text = "This action cannot be undone.",
        style = MaterialTheme.typography.bodyMedium.copy(
          textAlign = TextAlign.Center,
          color = Color.Gray,
          fontWeight = FontWeight.SemiBold,
        ),
        modifier = Modifier.padding(bottom = 24.dp),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .height(50.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = Color.LightGray,
            contentColor = Color.Black,
          ),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("Cancel")
        }

        Button(
          onClick = {
            onConfirm()
          },
          modifier = Modifier
            .weight(1f)
            .height(50.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = Color.Red,
          ),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("Delete")
        }
      }

      Spacer(modifier = Modifier.height(80.dp))
    }
  }
}

