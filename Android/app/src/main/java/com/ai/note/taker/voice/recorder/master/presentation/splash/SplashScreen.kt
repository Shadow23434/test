package com.ai.note.taker.voice.recorder.master.presentation.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue2

/*
 * Created by DucHH on 18/11/25
 */

@Composable
fun SplashScreen(
  onNavigateToLogin: () -> Unit,
  onNavigateToHome: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: SplashScreenViewModel = hiltViewModel(),
) {
  val destination by viewModel.destination.collectAsStateWithLifecycle()

  LaunchedEffect(destination) {
    when (destination) {
      is SplashDestination.Login -> onNavigateToLogin()
      is SplashDestination.Home -> onNavigateToHome()
      SplashDestination.None -> Unit
    }
  }

  // val statusBarPadding = WindowInsets.statusBars.asPaddingValues() // Removed

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(PrimaryBlue2),
      // .padding(top = statusBarPadding.calculateTopPadding() + 8.dp), // Removed
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // App Logo/Name
      Text(
        text = "Auto CEO",
        style = MaterialTheme.typography.displayLarge.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 48.sp,
          color = Color.White,
        ),
      )

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "Auto CEO Taker",
        style = MaterialTheme.typography.titleMedium.copy(
          color = Color.White.copy(alpha = 0.9f),
        ),
      )

      Spacer(modifier = Modifier.height(48.dp))

      // Loading indicator
      CircularProgressIndicator(
        modifier = Modifier.size(48.dp),
        color = Color.White,
        strokeWidth = 4.dp,
      )
    }
  }
}
