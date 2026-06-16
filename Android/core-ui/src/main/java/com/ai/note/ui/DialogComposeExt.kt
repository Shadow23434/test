package com.ai.note.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Dialog and Bottom Sheet Extensions for Compose
 */

// ==================== Dialog Extensions ====================

/**
 * Simple alert dialog with title and message
 */
@Composable
fun SimpleAlertDialog(
  title: String,
  message: String,
  confirmText: String = "OK",
  dismissText: String? = null,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit = {},
  onDismissRequest: () -> Unit = onDismiss,
) {
  AlertDialog(
    onDismissRequest = onDismissRequest,
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
      )
    },
    confirmButton = {
      TextButton(onClick = onConfirm) {
        Text(confirmText)
      }
    },
    dismissButton = dismissText?.let {
      {
        TextButton(onClick = onDismiss) {
          Text(it)
        }
      }
    },
  )
}

/**
 * Loading dialog with circular progress indicator
 */
@Composable
fun LoadingDialog(message: String = "Loading...", onDismissRequest: () -> Unit = {}) {
  Dialog(
    onDismissRequest = onDismissRequest,
    properties = DialogProperties(
      dismissOnBackPress = false,
      dismissOnClickOutside = false,
    ),
  ) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      shape = RoundedCornerShape(16.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        CircularProgressIndicator(
          modifier = Modifier.size(48.dp),
          strokeWidth = 4.dp,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = message,
          style = MaterialTheme.typography.bodyLarge,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

/**
 * Custom dialog with content
 */
@Composable
fun CustomDialog(
  onDismissRequest: () -> Unit,
  properties: DialogProperties = DialogProperties(),
  content: @Composable () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismissRequest,
    properties = properties,
  ) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      shape = RoundedCornerShape(16.dp),
    ) {
      content()
    }
  }
}

/**
 * Input dialog with text field
 */
@Composable
fun InputDialog(
  title: String,
  hint: String = "",
  initialValue: String = "",
  confirmText: String = "OK",
  dismissText: String = "Cancel",
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit,
  onDismissRequest: () -> Unit = onDismiss,
) {
  var text by remember { mutableStateOf(initialValue) }

  AlertDialog(
    onDismissRequest = onDismissRequest,
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        placeholder = { Text(hint) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
    },
    confirmButton = {
      TextButton(
        onClick = { onConfirm(text) },
        enabled = text.isNotBlank(),
      ) {
        Text(confirmText)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(dismissText)
      }
    },
  )
}

/**
 * Selection dialog with list of options
 */
@Composable
fun <T> SelectionDialog(
  title: String,
  options: List<T>,
  selectedOption: T? = null,
  optionText: (T) -> String = { it.toString() },
  onOptionSelected: (T) -> Unit,
  onDismiss: () -> Unit,
  onDismissRequest: () -> Unit = onDismiss,
) {
  AlertDialog(
    onDismissRequest = onDismissRequest,
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column {
        options.forEach { option ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onOptionSelected(option) }
              .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RadioButton(
              selected = option == selectedOption,
              onClick = { onOptionSelected(option) },
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = optionText(option),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}

// ==================== Snackbar Extensions ====================

/**
 * Remember snackbar host state with helper functions
 */
@Composable
fun rememberSnackbarState(): SnackbarHostState = remember { SnackbarHostState() }

/**
 * Show snackbar with message
 */
suspend fun SnackbarHostState.showSnackbar(
  message: String,
  actionLabel: String? = null,
  withDismissAction: Boolean = false,
  duration: SnackbarDuration = SnackbarDuration.Short,
): SnackbarResult = showSnackbar(
  message = message,
  actionLabel = actionLabel,
  withDismissAction = withDismissAction,
  duration = duration,
)

/**
 * Show error snackbar
 */
suspend fun SnackbarHostState.showErrorSnackbar(
  message: String,
  actionLabel: String? = "Retry",
  duration: SnackbarDuration = SnackbarDuration.Long,
): SnackbarResult = showSnackbar(
  message = message,
  actionLabel = actionLabel,
  withDismissAction = true,
  duration = duration,
)

/**
 * Show success snackbar
 */
suspend fun SnackbarHostState.showSuccessSnackbar(
  message: String,
  duration: SnackbarDuration = SnackbarDuration.Short,
): SnackbarResult = showSnackbar(
  message = message,
  duration = duration,
)

// ==================== Bottom Sheet Extensions ====================

/**
 * Remember modal bottom sheet state
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberModalBottomSheetState(skipPartiallyExpanded: Boolean = false): SheetState =
  rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)

/**
 * Simple bottom sheet with content
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleBottomSheet(
  onDismissRequest: () -> Unit,
  sheetState: SheetState = rememberModalBottomSheetState(),
  content: @Composable ColumnScope.() -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismissRequest,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
    ) {
      content()
    }
  }
}

// ==================== Dialog State Management ====================

/**
 * Dialog state holder
 */
@Stable
class DialogState {
  private var _isVisible by mutableStateOf(false)
  val isVisible: Boolean get() = _isVisible

  fun show() {
    _isVisible = true
  }

  fun hide() {
    _isVisible = false
  }

  fun toggle() {
    _isVisible = !_isVisible
  }
}

/**
 * Remember dialog state
 */
@Composable
fun rememberDialogState(initialValue: Boolean = false): DialogState =
  remember { DialogState().apply { if (initialValue) show() } }
