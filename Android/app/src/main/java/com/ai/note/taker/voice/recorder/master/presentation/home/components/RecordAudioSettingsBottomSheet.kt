package com.ai.note.taker.voice.recorder.master.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Created by DucHH on 18/11/25
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordAudioSettingsBottomSheet(
  sheetState: SheetState,
  selectedLanguageCode: String,
  onDismiss: () -> Unit,
  onStartRecording: () -> Unit,
  onSelectLanguage: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val languageDisplay = when (selectedLanguageCode) {
    "vi" -> "🇻🇳" to "Vietnamese"
    "en" -> "🇺🇸" to "English"
    else -> "🇺🇸" to "English"
  }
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
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 16.dp),
      ) {
        androidx.compose.foundation.layout.Box(
          modifier = Modifier
            .size(48.dp)
            .background(Color(0xFFE3F2FD), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "🎙️",
            fontSize = 24.sp,
          )
        }
        Spacer(modifier = Modifier.size(12.dp))
        Column {
          Text(
            text = "Record Audio",
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
            ),
          )
        }
      }

      Text(
        text = "Auto CEO will record and generate summary about your meeting",
        style = MaterialTheme.typography.bodyMedium.copy(
          color = Color.Gray,
        ),
        modifier = Modifier.padding(bottom = 24.dp),
      )

      Text(
        text = "Recording Language",
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = FontWeight.SemiBold,
        ),
        modifier = Modifier.padding(bottom = 8.dp),
      )

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onSelectLanguage),
        colors = CardDefaults.cardColors(
          containerColor = Color.White,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = languageDisplay.first,
              fontSize = 24.sp,
            )
            Spacer(modifier = Modifier.size(12.dp))
            Text(
              text = languageDisplay.second,
              style = MaterialTheme.typography.bodyLarge,
            )
          }
          Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.Gray,
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = onStartRecording,
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = Color(0xFF3B82F6),
          contentColor = Color.White,
        ),
        shape = RoundedCornerShape(16.dp),
      ) {
        Text(
          text = "Start Recording",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.SemiBold,
          ),
        )
      }
    }
  }
}

