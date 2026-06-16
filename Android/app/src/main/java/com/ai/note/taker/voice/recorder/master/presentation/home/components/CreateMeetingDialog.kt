package com.ai.note.taker.voice.recorder.master.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ai.note.taker.voice.recorder.master.presentation.home.CreateMeetingDialogState
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue

/*
 * Created by DucHH on 20/11/25
 */

@Composable
fun CreateMeetingDialog(
  dialogState: CreateMeetingDialogState,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
  onTitleChange: (String) -> Unit,
  onDescriptionChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (dialogState.isVisible) {
    Dialog(onDismissRequest = onDismiss) {
      Card(
        modifier = modifier
          .fillMaxWidth()
          .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
          containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
      ) {
        Column(
          modifier = Modifier
            .padding(24.dp)
            .fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "New Recording",
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 22.sp
            ),
            color = Color.Black,
            modifier = Modifier.align(Alignment.Start)
          )

          Spacer(modifier = Modifier.height(24.dp))

          OutlinedTextField(
            value = dialogState.title,
            onValueChange = onTitleChange,
            label = { Text("Title") },
            placeholder = { Text("Enter meeting title") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = PrimaryBlue,
              focusedLabelColor = PrimaryBlue,
              cursorColor = PrimaryBlue
            )
          )

          Spacer(modifier = Modifier.height(32.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
          ) {
            TextButton(
              onClick = onDismiss,
              shape = RoundedCornerShape(12.dp)
            ) {
              Text(
                text = "Cancel",
                style = MaterialTheme.typography.bodyLarge.copy(
                  fontWeight = FontWeight.Medium
                ),
                color = Color.Gray
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
              onClick = onConfirm,
              enabled = dialogState.title.isNotBlank(),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryBlue,
                disabledContainerColor = PrimaryBlue.copy(alpha = 0.5f)
              )
            ) {
              Text(
                text = "Create",
                style = MaterialTheme.typography.bodyLarge.copy(
                  fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
              )
            }
          }
        }
      }
    }
  }
}

