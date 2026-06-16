package com.ai.note.taker.voice.recorder.master.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ai.note.domain.model.Meeting
import com.ai.note.taker.voice.recorder.master.presentation.theme.LightGrayBackground
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue2
import com.ai.note.taker.voice.recorder.master.presentation.home.components.CreateMeetingDialog
import com.ai.note.taker.voice.recorder.master.presentation.home.components.CreateRecordingBottomSheet
import com.ai.note.taker.voice.recorder.master.presentation.home.components.RecordAudioSettingsBottomSheet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

/*
 * Created by DucHH on 17/11/25
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
  uiState: HomeUiState,
  dialogState: CreateMeetingDialogState,
  onEvent: (HomeEvent) -> Unit,
  onLogout: () -> Unit,
  onNavigateToSettings: () -> Unit,
  onNavigateToTasks: () -> Unit,
  onNavigateToMeetingDetail: (String) -> Unit,
  onNavigateToRecordAudio: (String, String) -> Unit,
  onNavigateToLanguageSelection: (String, (String) -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedTab by remember { mutableIntStateOf(0) }
  var showCreateBottomSheet by rememberSaveable { mutableStateOf(false) }
  var showRecordAudioBottomSheet by rememberSaveable { mutableStateOf(false) }
  var selectedLanguageCode by rememberSaveable { mutableStateOf("en") }

  val createSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val recordAudioSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val scope = rememberCoroutineScope()

  // Handle Unauthorized state - navigate to login
  androidx.compose.runtime.LaunchedEffect(uiState) {
    if (uiState is HomeUiState.Unauthorized) {
      onLogout()
    }
  }

  // Debug log
  androidx.compose.runtime.LaunchedEffect(selectedLanguageCode, showRecordAudioBottomSheet) {
    timber.log.Timber.tag("HomeScreen").d("Language: $selectedLanguageCode, ShowSheet: $showRecordAudioBottomSheet")
  }

  Scaffold(
    bottomBar = {
      BottomNavigationBar(
        selectedTab = selectedTab,
        onTabSelected = { tab ->
          if (tab == 1) {
            onNavigateToTasks()
          } else {
            selectedTab = tab
          }
        },
        onCreateClick = {
          onEvent(HomeEvent.OnCreateRecordingClick)
          showCreateBottomSheet = true
        },
      )
    },
    modifier = modifier,
  ) { paddingValues ->
    // val statusBarPadding = WindowInsets.statusBars.asPaddingValues() // Removed
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(LightGrayBackground),
    ) {
      item {
        Column(
          modifier = Modifier
            // .padding(top = statusBarPadding.calculateTopPadding() + 8.dp) // Removed
            .padding(16.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Home",
              style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
              ),
            )
            IconButton(
              onClick = onNavigateToSettings,
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White),
            ) {
              Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = PrimaryBlue2,
                modifier = Modifier.size(24.dp),
              )
            }
          }
          SearchBar(
            query = searchQuery,
            onQueryChange = {
              searchQuery = it
              onEvent(HomeEvent.OnSearchQueryChange(it))
            },
          )
          Spacer(modifier = Modifier.height(16.dp))
          CalendarConnectionCard(
            onClick = { onEvent(HomeEvent.OnConnectCalendarClick) },
          )
        }
      }

      when (uiState) {
        is HomeUiState.Loading -> {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator()
            }
          }
        }
        is HomeUiState.Unauthorized -> {
          // Do nothing, will auto navigate to login
        }
        is HomeUiState.Success -> {
          if (uiState.meetingsByDate.isEmpty()) {
            item {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(32.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "No recordings yet",
                  style = MaterialTheme.typography.bodyLarge,
                  color = Color.Gray,
                )
              }
            }
          } else {
            uiState.meetingsByDate.forEach { (date, meetings) ->
              item {
                DateHeader(
                  date = date,
                  onAllRecordingsClick = { onEvent(HomeEvent.OnAllRecordingsClick) },
                )
              }
              items(meetings) { meeting ->
                MeetingItem(
                  meeting = meeting,
                  onClick = {
                    onEvent(HomeEvent.OnMeetingItemClick(meeting.meetingId))
                    onNavigateToMeetingDetail(meeting.meetingId)
                  },
                )
              }
            }
          }
        }
        is HomeUiState.Error -> {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "Error: ${uiState.message}",
                  style = MaterialTheme.typography.bodyLarge,
                  color = Color.Red,
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = { onEvent(HomeEvent.OnRefresh) }) {
                  Text("Retry")
                }
              }
            }
          }
        }
      }
      item {
        BottomFeatureCard()
      }
    }

    if (showCreateBottomSheet) {
      CreateRecordingBottomSheet(
        sheetState = createSheetState,
        onDismiss = {
          scope.launch {
            createSheetState.hide()
          }.invokeOnCompletion {
            showCreateBottomSheet = false
          }
        },
        onRecordAudioClick = {
          scope.launch {
            createSheetState.hide()
          }.invokeOnCompletion {
            showCreateBottomSheet = false
            showRecordAudioBottomSheet = true
          }
        },
      )
    }

    if (showRecordAudioBottomSheet) {
      RecordAudioSettingsBottomSheet(
        sheetState = recordAudioSheetState,
        selectedLanguageCode = selectedLanguageCode,
        onDismiss = {
          scope.launch {
            recordAudioSheetState.hide()
          }.invokeOnCompletion {
            showRecordAudioBottomSheet = false
          }
        },
        onStartRecording = {
          scope.launch {
            recordAudioSheetState.hide()
          }.invokeOnCompletion {
            showRecordAudioBottomSheet = false
            onEvent(HomeEvent.OnShowCreateMeetingDialog)
          }
        },
        onSelectLanguage = {
          scope.launch {
            recordAudioSheetState.hide()
          }.invokeOnCompletion {
            showRecordAudioBottomSheet = false
            onNavigateToLanguageSelection(selectedLanguageCode) { newLanguageCode ->
              timber.log.Timber.tag("HomeScreen").d("Language callback received: $newLanguageCode")
              selectedLanguageCode = newLanguageCode
              showRecordAudioBottomSheet = true
              timber.log.Timber.tag("HomeScreen").d("Updated language to: $selectedLanguageCode, show sheet: $showRecordAudioBottomSheet")
            }
          }
        },
      )
    }

    // Create Meeting Dialog
    CreateMeetingDialog(
      dialogState = dialogState,
      onDismiss = { onEvent(HomeEvent.OnDismissCreateMeetingDialog) },
      onConfirm = {
        onEvent(HomeEvent.OnConfirmCreateMeeting { meetingId ->
          onNavigateToRecordAudio(meetingId, selectedLanguageCode)
        })
      },
      onTitleChange = { onEvent(HomeEvent.OnDialogTitleChange(it)) },
      onDescriptionChange = { onEvent(HomeEvent.OnDialogDescriptionChange(it)) }
    )
  }
}

@Composable
fun SearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  TextField(
    value = query,
    onValueChange = onQueryChange,
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp)),
    placeholder = {
      Text(
        text = "Search any recording",
        color = Color.Gray,
      )
    },
    leadingIcon = {
      Icon(
        imageVector = Icons.Default.Search,
        contentDescription = "Search",
        tint = Color.Gray,
      )
    },
    colors = TextFieldDefaults.colors(
      focusedContainerColor = Color.White,
      unfocusedContainerColor = Color.White,
      disabledContainerColor = Color.White,
      focusedIndicatorColor = Color.Transparent,
      unfocusedIndicatorColor = Color.Transparent,
    ),
    singleLine = true,
  )
}

@Composable
fun CalendarConnectionCard(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
    colors = CardDefaults.cardColors(
      containerColor = Color.Transparent,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          brush = Brush.horizontalGradient(
            colors = listOf(
              PrimaryBlue2,
              PrimaryBlue2,
            ),
          ),
        )
        .padding(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Keep Auto CEO with you",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = Color.White,
            ),
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Don't miss out on the chance\ntranscribing your meetings!",
            style = MaterialTheme.typography.bodySmall.copy(
              color = Color.White.copy(alpha = 0.9f),
            ),
          )
        }
        Box(
          modifier = Modifier
            .size(48.dp)
            .background(Color.White, RoundedCornerShape(8.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "📅",
            fontSize = 24.sp,
          )
        }
      }
    }
  }
}

@Composable
fun DateHeader(
  date: String,
  onAllRecordingsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = date,
      style = MaterialTheme.typography.bodyMedium.copy(
        color = Color.Gray,
      ),
    )
  }
}

@Composable
fun MeetingItem(
  meeting: Meeting,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
      .clickable(onClick = onClick),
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
        text = meeting.title ?: "Untitled Recording",
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.SemiBold,
        ),
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "${formatTime(meeting.createdAt)} • ${meeting.description ?: "0 sec"}",
        style = MaterialTheme.typography.bodySmall.copy(
          color = Color.Gray,
        ),
      )
    }
  }
}

@Composable
fun BottomFeatureCard(modifier: Modifier = Modifier) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .padding(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = Color.White,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "👋",
        fontSize = 24.sp,
        modifier = Modifier.padding(end = 12.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Discover What Auto CEO Can Do",
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
          ),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "• User struggles with note-taking",
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color.Gray,
          ),
        )
      }
    }
  }
}

@Composable
fun BottomNavigationBar(
  selectedTab: Int,
  onTabSelected: (Int) -> Unit,
  onCreateClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationBar(
    modifier = modifier,
    containerColor = Color.White,
  ) {
    NavigationBarItem(
      icon = {
        Icon(
          imageVector = Icons.Default.Home,
          contentDescription = "Home",
        )
      },
      label = { Text("Home") },
      selected = selectedTab == 0,
      onClick = { onTabSelected(0) },
      colors = NavigationBarItemDefaults.colors(
        selectedIconColor = Color(0xFF3B82F6),
        selectedTextColor = Color(0xFF3B82F6),
        unselectedIconColor = Color.Gray,
        unselectedTextColor = Color.Gray,
        indicatorColor = Color.Transparent,
      ),
    )
    Box(
      modifier = Modifier.weight(1f),
      contentAlignment = Alignment.Center,
    ) {
      FloatingActionButton(
        onClick = onCreateClick,
        containerColor = PrimaryBlue2,
        contentColor = Color.White,
        modifier = Modifier.size(56.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = "Add",
          modifier = Modifier.size(32.dp),
        )
      }
    }
    NavigationBarItem(
      icon = {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = "Task",
        )
      },
      label = { Text("Task") },
      selected = selectedTab == 1,
      onClick = { onTabSelected(1) },
      colors = NavigationBarItemDefaults.colors(
        selectedIconColor = PrimaryBlue2,
        selectedTextColor = PrimaryBlue2,
        unselectedIconColor = Color.Gray,
        unselectedTextColor = Color.Gray,
        indicatorColor = Color.Transparent,
      ),
    )
  }
}

fun formatTime(dateString: String): String {
  return try {
    val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    outputFormat.timeZone = java.util.TimeZone.getDefault()
    
    // Backend always returns UTC time (SET timezone = 'UTC')
    // Try different formats: with Z, without Z, with/without milliseconds
    val cleanDateString = dateString.removeSuffix("Z")
    
    val inputFormat = if (cleanDateString.contains(".")) {
      // Has milliseconds - could be 3 or 6 digits
      val milliPart = cleanDateString.substringAfter(".")
      if (milliPart.length > 3) {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS", Locale.getDefault())
      } else {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault())
      }
    } else {
      SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    }
    
    // Always treat input as UTC since backend sets timezone = 'UTC'
    inputFormat.timeZone = java.util.TimeZone.getTimeZone("UTC")
    
    val date = inputFormat.parse(cleanDateString) ?: return dateString
    outputFormat.format(date)
  } catch (e: Exception) {
    timber.log.Timber.e(e, "Failed to parse time: $dateString")
    dateString
  }
}
