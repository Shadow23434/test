package com.ai.note.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Compose Image Extensions using traditional Glide with Compose
 * Note: For full Glide Compose integration, add the Glide Compose dependency
 */

/**
 * Load image from URL with loading indicator
 */
@Composable
fun AsyncImageWithLoading(
  modifier: Modifier = Modifier,
  url: String?,
  contentDescription: String? = null,
  contentScale: ContentScale = ContentScale.Crop,
  placeholder: Painter? = null,
  error: Painter? = null,
  loading: @Composable (() -> Unit)? = {
    Box(
      modifier = Modifier.size(40.dp),
      contentAlignment = Alignment.Center,
    ) {
      CircularProgressIndicator(
        modifier = Modifier.size(30.dp),
        strokeWidth = 3.dp,
        color = Color.Blue,
      )
    }
  },
) {
  val context = LocalContext.current
  var isLoading by remember { mutableStateOf(true) }
  var hasError by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    when {
      isLoading -> {
        loading?.invoke()
      }
      hasError -> {
        error?.let { errorPainter ->
          Image(
            painter = errorPainter,
            contentDescription = contentDescription,
            modifier = Modifier.matchParentSize(),
            contentScale = contentScale,
          )
        }
      }
      else -> {
        // Image loaded successfully
        // Note: This is a simplified version. For full functionality,
        // consider using Coil or adding Glide Compose dependency
      }
    }
  }
}

/**
 * Simple placeholder for image loading
 * For production use, consider using Coil AsyncImage:
 * implementation("io.coil-kt:coil-compose:2.4.0")
 */
@Composable
fun AsyncImage(
  modifier: Modifier = Modifier,
  url: String?,
  contentDescription: String? = null,
  contentScale: ContentScale = ContentScale.Crop,
  placeholder: Painter? = null,
  error: Painter? = null,
) {
  // Placeholder implementation
  // For actual image loading, use Coil AsyncImage or add Glide Compose
  placeholder?.let { placeholderPainter ->
    Image(
      painter = placeholderPainter,
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = contentScale,
    )
  }
}

/**
 * Recommended: Use Coil AsyncImage instead
 * Add to your build.gradle: implementation("io.coil-kt:coil-compose:2.4.0")
 *
 * Example usage with Coil:
 * AsyncImage(
 *   model = url,
 *   contentDescription = contentDescription,
 *   modifier = modifier,
 *   contentScale = contentScale,
 *   placeholder = painterResource(R.drawable.placeholder),
 *   error = painterResource(R.drawable.error)
 * )
 */
