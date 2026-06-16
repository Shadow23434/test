package com.ai.note.taker.voice.recorder.master.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue2

/*
 * Created by DucHH on 18/11/25
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRecordingBottomSheet(
  sheetState: SheetState,
  onDismiss: () -> Unit,
  onRecordAudioClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    modifier = modifier,
    containerColor = Color.White,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .padding(bottom = 32.dp),
    ) {
      CreateRecordingOption(
        icon = Icons.Default.Mic,
        iconTint = PrimaryBlue2,
        iconBackground = Color(0xFFE3F2FD),
        title = "Record Audio",
        onClick = onRecordAudioClick,
      )
    }
  }
}

@Composable
fun CreateRecordingOption(
  icon: ImageVector,
  iconTint: Color,
  iconBackground: Color,
  title: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
    colors = CardDefaults.cardColors(
      containerColor = Color.White,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    shape = RoundedCornerShape(16.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      androidx.compose.foundation.layout.Box(
        modifier = Modifier
          .size(48.dp)
          .background(iconBackground, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(24.dp),
        )
      }

      Spacer(modifier = Modifier.width(16.dp))

      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge.copy(
          fontWeight = FontWeight.Medium,
        ),
        modifier = Modifier.weight(1f),
      )

      Icon(
        imageVector = Icons.Default.KeyboardArrowRight,
        contentDescription = null,
        tint = Color.Gray,
      )
    }
  }
}
