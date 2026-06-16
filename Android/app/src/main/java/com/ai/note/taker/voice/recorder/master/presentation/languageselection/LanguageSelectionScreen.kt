package com.ai.note.taker.voice.recorder.master.presentation.languageselection

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Created by DucHH on 18/11/25
 */

data class RecordingLanguage(
  val code: String,
  val name: String,
  val nativeName: String,
  val flag: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelectionScreen(
  selectedLanguageCode: String,
  onBack: () -> Unit,
  onLanguageSelected: (RecordingLanguage) -> Unit,
  modifier: Modifier = Modifier,
) {
  // val statusBarPadding = WindowInsets.statusBars.asPaddingValues() // Removed
  
  val languages = remember {
    listOf(
      RecordingLanguage(
        code = "vi",
        name = "Vietnamese",
        nativeName = "Tiếng Việt",
        flag = "🇻🇳",
      ),
      RecordingLanguage(
        code = "en",
        name = "English",
        nativeName = "English",
        flag = "🇺🇸",
      ),
    )
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Recording Language",
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.SemiBold,
            ),
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.White,
        ),
        // modifier = Modifier.padding(top = statusBarPadding.calculateTopPadding()), // Removed
      )
    },
    containerColor = Color(0xFFF5F5F5),
    modifier = modifier,
  ) { paddingValues ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
      item {
        Text(
          text = "All languages",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = Color.Gray,
          ),
          modifier = Modifier.padding(vertical = 8.dp),
        )
      }
      
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(
            containerColor = Color.White,
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
          shape = RoundedCornerShape(12.dp),
        ) {
          Column {
            languages.forEachIndexed { index, language ->
              LanguageItem(
                language = language,
                isSelected = language.code == selectedLanguageCode,
                onClick = {
                  onLanguageSelected(language)
                },
              )
              if (index < languages.size - 1) {
                androidx.compose.foundation.layout.Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(Color(0xFFE5E5E5))
                    .size(width = 1.dp, height = 1.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun LanguageItem(
  language: RecordingLanguage,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = language.flag,
      fontSize = 28.sp,
    )
    
    Spacer(modifier = Modifier.size(12.dp))
    
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = language.name,
        style = MaterialTheme.typography.bodyLarge.copy(
          fontWeight = FontWeight.Medium,
        ),
      )
      Text(
        text = language.nativeName,
        style = MaterialTheme.typography.bodySmall.copy(
          color = Color.Gray,
        ),
      )
    }
    
    if (isSelected) {
      androidx.compose.foundation.layout.Box(
        modifier = Modifier
          .size(24.dp)
          .background(Color(0xFF3B82F6), androidx.compose.foundation.shape.CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = "Selected",
          tint = Color.White,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

