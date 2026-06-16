package com.ai.note.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Text Input and Flow handling utilities for Compose
 */

/**
 * Create a flow of text changes from a String state
 */
@Composable
fun rememberTextChangesFlow(text: String): Flow<String> = remember(text) {
  callbackFlow<String> {
    trySend(text)
    awaitClose { }
  }.distinctUntilChanged()
}

/**
 * TextField with text changes flow
 */
@Composable
fun TextFieldWithFlow(
  value: String,
  onValueChange: (String) -> Unit,
  onTextChange: ((String) -> Unit)? = null,
  modifier: Modifier = Modifier,
  label: String? = null,
  placeholder: String? = null,
  leadingIcon: @Composable (() -> Unit)? = null,
  trailingIcon: @Composable (() -> Unit)? = null,
  isError: Boolean = false,
  keyboardType: KeyboardType = KeyboardType.Text,
  imeAction: ImeAction = ImeAction.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  singleLine: Boolean = true,
  maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
  enabled: Boolean = true,
) {
  OutlinedTextField(
    value = value,
    onValueChange = { newValue ->
      onValueChange(newValue)
      onTextChange?.invoke(newValue)
    },
    modifier = modifier,
    label = label?.let { { Text(it) } },
    placeholder = placeholder?.let { { Text(it) } },
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    isError = isError,
    keyboardOptions = KeyboardOptions(
      keyboardType = keyboardType,
      imeAction = imeAction,
    ),
    keyboardActions = keyboardActions,
    singleLine = singleLine,
    maxLines = maxLines,
    enabled = enabled,
  )
}

/**
 * TextField that automatically focuses when requested
 */
@Composable
fun FocusableTextField(
  value: String,
  onValueChange: (String) -> Unit,
  shouldFocus: Boolean = false,
  modifier: Modifier = Modifier,
  label: String? = null,
  placeholder: String? = null,
  leadingIcon: @Composable (() -> Unit)? = null,
  trailingIcon: @Composable (() -> Unit)? = null,
  isError: Boolean = false,
  keyboardType: KeyboardType = KeyboardType.Text,
  imeAction: ImeAction = ImeAction.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  singleLine: Boolean = true,
  maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
  enabled: Boolean = true,
  onFocusChanged: ((Boolean) -> Unit)? = null,
) {
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(shouldFocus) {
    if (shouldFocus) {
      focusRequester.requestFocus()
    }
  }

  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier
      .focusRequester(focusRequester)
      .onFocusChanged { focusState ->
        onFocusChanged?.invoke(focusState.isFocused)
      },
    label = label?.let { { Text(it) } },
    placeholder = placeholder?.let { { Text(it) } },
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    isError = isError,
    keyboardOptions = KeyboardOptions(
      keyboardType = keyboardType,
      imeAction = imeAction,
    ),
    keyboardActions = keyboardActions,
    singleLine = singleLine,
    maxLines = maxLines,
    enabled = enabled,
  )
}

/**
 * TextField that clears focus and hides keyboard when clicking outside
 */
@Composable
fun ClearFocusTextField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  label: String? = null,
  placeholder: String? = null,
  leadingIcon: @Composable (() -> Unit)? = null,
  trailingIcon: @Composable (() -> Unit)? = null,
  isError: Boolean = false,
  keyboardType: KeyboardType = KeyboardType.Text,
  imeAction: ImeAction = ImeAction.Default,
  singleLine: Boolean = true,
  maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
  enabled: Boolean = true,
) {
  val focusManager = LocalFocusManager.current

  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier,
    label = label?.let { { Text(it) } },
    placeholder = placeholder?.let { { Text(it) } },
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    isError = isError,
    keyboardOptions = KeyboardOptions(
      keyboardType = keyboardType,
      imeAction = imeAction,
    ),
    keyboardActions = KeyboardActions(
      onDone = {
        focusManager.clearFocus()
      },
    ),
    singleLine = singleLine,
    maxLines = maxLines,
    enabled = enabled,
  )
}

/**
 * Search TextField with built-in search functionality
 */
@Composable
fun SearchTextField(
  modifier: Modifier = Modifier.fillMaxWidth(),
  query: String,
  onQueryChange: (String) -> Unit,
  onSearch: (String) -> Unit,
  placeholder: String = "Search...",
  enabled: Boolean = true,
) {
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    modifier = modifier,
    placeholder = { Text(placeholder) },
    keyboardOptions = KeyboardOptions(
      keyboardType = KeyboardType.Text,
      imeAction = ImeAction.Search,
    ),
    keyboardActions = KeyboardActions(
      onSearch = {
        onSearch(query)
      },
    ),
    singleLine = true,
    enabled = enabled,
  )
}
