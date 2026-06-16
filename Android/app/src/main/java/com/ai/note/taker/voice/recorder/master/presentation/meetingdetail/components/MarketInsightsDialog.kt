package com.ai.note.taker.voice.recorder.master.presentation.meetingdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ai.note.domain.model.MarketInsights
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue
import com.ai.note.taker.voice.recorder.master.presentation.theme.LightGrayBackground
import com.ai.note.taker.voice.recorder.master.presentation.theme.TextGray

/*
 * Created by DucHH on 29/11/25
 */

@Composable
fun MarketInsightsDialog(
  isLoading: Boolean,
  marketInsights: MarketInsights?,
  onDismiss: () -> Unit,
  onSubmit: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var queryText by remember { mutableStateOf("") }
  val clipboardManager = LocalClipboardManager.current

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      dismissOnBackPress = true,
      dismissOnClickOutside = true,
      usePlatformDefaultWidth = false
    )
  ) {
    Surface(
      modifier = modifier
        .fillMaxWidth(0.95f)
        .fillMaxHeight(0.85f),
      shape = RoundedCornerShape(24.dp),
      color = Color.White,
      tonalElevation = 8.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp)
      ) {
        // Header
        Text(
          text = "Market Insights",
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp
          ),
          color = Color.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (marketInsights == null) {
          // Input Section
          Text(
            text = "Enter your market query:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(8.dp))

          OutlinedTextField(
            value = queryText,
            onValueChange = { queryText = it },
            modifier = Modifier
              .fillMaxWidth()
              .height(120.dp),
            placeholder = {
              Text("E.g., Analyze the AI technology market in Southeast Asia...")
            },
            enabled = !isLoading,
            maxLines = 5,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = PrimaryBlue,
              focusedLabelColor = PrimaryBlue,
              cursorColor = PrimaryBlue
            )
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Action Buttons
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            TextButton(
              onClick = onDismiss,
              modifier = Modifier.weight(1f),
              enabled = !isLoading,
              shape = RoundedCornerShape(12.dp)
            ) {
              Text(
                text = "Cancel",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = Color.Gray
              )
            }

            Button(
              onClick = { onSubmit(queryText) },
              modifier = Modifier.weight(1f),
              enabled = !isLoading && queryText.isNotBlank(),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryBlue,
                disabledContainerColor = PrimaryBlue.copy(alpha = 0.5f)
              )
            ) {
              if (isLoading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  color = Color.White,
                  strokeWidth = 2.dp
                )
              } else {
                Text(
                  text = "Get Insights",
                  style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                  color = Color.White
                )
              }
            }
          }
        } else {
          // Results Section
          Text(
            text = "Query:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = marketInsights.query,
            style = MaterialTheme.typography.bodyMedium,
            color = TextGray
          )

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = "Insights:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
          )

          Spacer(modifier = Modifier.height(8.dp))

          // Scrollable Insights Content
          Surface(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = LightGrayBackground
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
            ) {
              Text(
                text = marketInsights.insights,
                style = MaterialTheme.typography.bodyMedium,
                color = TextGray
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Action Buttons for Results
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            OutlinedButton(
              onClick = {
                clipboardManager.setText(AnnotatedString(marketInsights.insights))
              },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue)
            ) {
              Text("Copy")
            }

            Button(
              onClick = {
                queryText = ""
                onDismiss()
              },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
              Text(
                text = "Close",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
              )
            }
          }
        }
      }
    }
  }
}
