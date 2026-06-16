package com.ai.note.taker.voice.recorder.master.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue2

/*
 * Created by DucHH on 18/11/25
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
  uiState: SettingsUiState,
  onEvent: (SettingsEvent) -> Unit,
  onLogout: () -> Unit,
  onNavigateToHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier,
  ) { paddingValues ->
    // val statusBarPadding = WindowInsets.statusBars.asPaddingValues() // Removed

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(Color(0xFFF5F5F5)),
    ) {
    item {
      Column(
        modifier = Modifier
          .padding(16.dp),
      ) {
        Text(
          text = "Settings",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
          ),
          modifier = Modifier.padding(bottom = 16.dp),
        )
        UserProfileCard(
          userName = uiState.userName,
          userEmail = uiState.userEmail,
        )
      }
    }

    item {
      Spacer(modifier = Modifier.height(16.dp))
      SettingsCard {
        SettingsItemWithText(
          icon = Icons.Default.Phone,
          iconTint = PrimaryBlue2,
          title = "App version",
          text = uiState.appVersion,
        )
        SettingsDivider()
        SettingsItem(
          icon = Icons.AutoMirrored.Filled.Logout,
          iconTint = PrimaryBlue2,
          title = "Log out",
          onClick = {
            onEvent(SettingsEvent.OnLogoutClick)
            onLogout()
          },
        )
      }
    }


      item {
        Spacer(modifier = Modifier.height(80.dp))
      }
    }
  }
}

@Composable
fun UserProfileCard(
  userName: String,
  userEmail: String,
  modifier: Modifier = Modifier,
) {
  val avatarLetter = userName.firstOrNull()?.uppercaseChar()?.toString() ?: "U"

  Card(
    modifier = modifier.fillMaxWidth(),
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
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .background(PrimaryBlue2),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = avatarLetter,
          style = MaterialTheme.typography.titleLarge.copy(
            color = Color.White,
            fontWeight = FontWeight.Bold,
          ),
        )
      }
      Spacer(modifier = Modifier.size(12.dp))
      Column {
        Text(
          text = userName,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.SemiBold,
          ),
        )
        Text(
          text = userEmail,
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color.Gray,
          ),
        )
      }
    }
  }
}


@Composable
fun SettingsCard(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
    colors = CardDefaults.cardColors(
      containerColor = Color.White,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    content()
  }
}

@Composable
fun SettingsItem(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(24.dp),
      )
      Spacer(modifier = Modifier.size(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
      contentDescription = null,
      tint = Color.Gray,
    )
  }
}


@Composable
fun SettingsItemWithText(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  text: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(24.dp),
      )
      Spacer(modifier = Modifier.size(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
      )
    }
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium.copy(
        color = Color.Gray,
      ),
    )
  }
}

@Composable
fun SettingsDivider() {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(1.dp)
      .padding(horizontal = 16.dp)
      .background(Color(0xFFE5E5E5)),
  )
}

