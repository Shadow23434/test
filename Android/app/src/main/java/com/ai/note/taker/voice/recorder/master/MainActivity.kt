package com.ai.note.taker.voice.recorder.master

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavType
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ai.note.domain.model.Task
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.compose.composable
import androidx.navigation.compose.NavHost
import com.ai.note.data.utils.NetworkMonitor
import timber.log.Timber
import com.ai.note.taker.voice.recorder.master.presentation.home.HomeScreen
import com.ai.note.taker.voice.recorder.master.presentation.languageselection.LanguageSelectionScreen
import com.ai.note.taker.voice.recorder.master.presentation.login.LoginScreen
import com.ai.note.taker.voice.recorder.master.presentation.meetingdetail.MeetingDetailScreen
import com.ai.note.taker.voice.recorder.master.presentation.recordaudio.RecordAudioScreen
import com.ai.note.taker.voice.recorder.master.presentation.register.RegisterScreen
import com.ai.note.taker.voice.recorder.master.presentation.settings.SettingsScreen
import com.ai.note.taker.voice.recorder.master.presentation.splash.SplashScreen
import com.ai.note.taker.voice.recorder.master.presentation.task.TaskScreen
import com.ai.note.taker.voice.recorder.master.presentation.taskdetail.TaskDetailScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.unit.dp

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

  @Inject
  internal lateinit var networkMonitor: NetworkMonitor

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    WindowCompat.setDecorFitsSystemWindows(window, false)
    window.statusBarColor = android.graphics.Color.WHITE
    val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
    windowInsetsController.apply {
      show(WindowInsetsCompat.Type.statusBars())
      isAppearanceLightStatusBars = true
    }

    setContent {
      MaterialTheme {
        Surface(
          modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
          color = androidx.compose.ui.graphics.Color.White,
        ) {
          MainScreen(networkMonitor = networkMonitor)
        }
      }
    }
  }
}

@Composable
private fun MainScreen(networkMonitor: NetworkMonitor) {
  val navController = rememberNavController()
  var showNoInternetDialog by remember { mutableStateOf(false) }
  var languageSelectionCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }
  var selectedTaskForDetail by remember { mutableStateOf<Task?>(null) }

  LaunchedEffect(Unit) {
    networkMonitor.isOnline.collect { isOnline ->
      showNoInternetDialog = !isOnline
    }
  }

  NavHost(
    navController = navController,
    startDestination = "splash",
    enterTransition = { fadeIn(animationSpec = tween(150)) },
    exitTransition = { fadeOut(animationSpec = tween(150)) },
    popEnterTransition = { fadeIn(animationSpec = tween(150)) },
    popExitTransition = { fadeOut(animationSpec = tween(150)) },
  ) {
    composable("splash") {
      SplashScreen(
        onNavigateToLogin = {
          navController.navigate("login") {
            popUpTo("splash") { inclusive = true }
          }
        },
        onNavigateToHome = {
          navController.navigate("home") {
            popUpTo("splash") { inclusive = true }
          }
        },
      )
    }
    composable("register") {
      RegisterScreen(
        onNavigateToLogin = {
          navController.navigate("login") {
            popUpTo("register") { inclusive = true }
          }
        },
      )
    }
    composable("login") {
      LoginScreen(
        onNavigateToRegister = {
          navController.navigate("register")
        },
        onLoginSuccess = {
          navController.navigate("home") {
            popUpTo("login") { inclusive = true }
          }
        },
      )
    }
    composable("home") {
      HomeScreen(
        onLogout = {
          navController.navigate("login") {
            popUpTo(0) { inclusive = true }
          }
        },
        onNavigateToSettings = {
          navController.navigate("settings")
        },
        onNavigateToTasks = {
          navController.navigate("tasks")
        },
        onNavigateToMeetingDetail = { meetingId ->
          navController.navigate("meeting_detail/$meetingId")
        },
        onNavigateToRecordAudio = { meetingId, languageCode ->
          navController.navigate("record_audio/$meetingId/$languageCode")
        },
        onNavigateToLanguageSelection = { selectedCode, callback ->
          Timber.tag("MainActivity").d("Navigate to language selection with code: $selectedCode")
          languageSelectionCallback = callback
          navController.navigate("language_selection/$selectedCode")
        },
      )
    }
    composable("settings") {
      SettingsScreen(
        onLogout = {
          navController.navigate("login") {
            popUpTo(0) { inclusive = true }
          }
        },
        onNavigateToHome = {
          navController.popBackStack()
        },
      )
    }
    composable("tasks") {
      TaskScreen(
        onNavigateToTaskDetail = { task ->
          selectedTaskForDetail = task
          navController.navigate("task_detail")
        },
        onLogout = {
          navController.navigate("login") {
            popUpTo(0) { inclusive = true }
          }
        },
      )
    }
    composable("task_detail") {
      selectedTaskForDetail?.let { task ->
        TaskDetailScreen(
          task = task,
          onNavigateBack = {
            navController.popBackStack()
          },
        )
      }
    }
    composable(
      route = "meeting_detail/{meetingId}",
      arguments = listOf(navArgument("meetingId") { type = NavType.StringType }),
    ) {
      MeetingDetailScreen(
        onBack = {
          navController.popBackStack()
        },
      )
    }
    composable(
      route = "record_audio/{meetingId}/{languageCode}",
      arguments = listOf(
        navArgument("meetingId") { type = NavType.StringType },
        navArgument("languageCode") { type = NavType.StringType },
      ),
    ) { backStackEntry ->
      val meetingId = backStackEntry.arguments?.getString("meetingId") ?: ""
      val languageCode = backStackEntry.arguments?.getString("languageCode") ?: "en"
      RecordAudioScreen(
        meetingId = meetingId,
        languageCode = languageCode,
        onBack = {
          navController.popBackStack()
        },
      )
    }
    composable(
      route = "language_selection/{selectedCode}",
      arguments = listOf(navArgument("selectedCode") { type = NavType.StringType }),
    ) { backStackEntry ->
      val selectedCode = backStackEntry.arguments?.getString("selectedCode") ?: "en"
      LanguageSelectionScreen(
        selectedLanguageCode = selectedCode,
        onBack = {
          navController.popBackStack()
        },
        onLanguageSelected = { language ->
          Timber.tag("MainActivity").d("Language selected: ${language.code}")
          languageSelectionCallback?.invoke(language.code)
          Timber.tag("MainActivity").d("Callback invoked, clearing and navigating back")
          languageSelectionCallback = null
          navController.popBackStack()
        },
      )
    }
  }
}

