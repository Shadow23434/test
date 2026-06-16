package com.ai.note.taker.voice.recorder.master.presentation.login

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ai.note.taker.voice.recorder.master.R
import com.ai.note.taker.voice.recorder.master.presentation.theme.LightBlueBackground
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue
import com.ai.note.taker.voice.recorder.master.presentation.theme.TextBlue
import com.ai.note.taker.voice.recorder.master.presentation.theme.TextGray
import com.ai.note.taker.voice.recorder.master.presentation.theme.WhiteBackground

/*
 * Created by DucHH on 17/11/25
 */


@Composable
fun LoginScreenContent(
  uiState: LoginUiState,
  onEvent: (LoginEvent) -> Unit,
  onNavigateToRegister: () -> Unit,
  onLoginSuccess: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }

  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState) {
    when (uiState) {
      is LoginUiState.Success -> {
        Toast.makeText(context, uiState.message, Toast.LENGTH_SHORT).show()
        onEvent(LoginEvent.OnResetState)
        onLoginSuccess()
      }

      is LoginUiState.Error -> {
        Toast.makeText(context, uiState.message, Toast.LENGTH_SHORT).show()
        onEvent(LoginEvent.OnResetState)
      }

      else -> Unit
    }
  }

  // val statusBarPadding = WindowInsets.statusBars.asPaddingValues() // Removed

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    modifier = modifier.background(WhiteBackground),
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(WhiteBackground)
        .padding(paddingValues)
        // .padding(top = statusBarPadding.calculateTopPadding()) // Removed
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.Start,
    ) {
      Spacer(modifier = Modifier.height(63.dp))

      Text(
        text = stringResource(R.string.hello),
        style = TextStyle(
          fontSize = 24.sp,
          fontWeight = FontWeight.SemiBold,
          color = PrimaryBlue,
        ),
        modifier = Modifier.align(Alignment.CenterHorizontally),
      )

      Spacer(modifier = Modifier.height(78.dp))

      Text(
        text = stringResource(R.string.welcome),
        style = TextStyle(
          fontSize = 24.sp,
          fontWeight = FontWeight.SemiBold,
          color = PrimaryBlue,
        ),
        modifier = Modifier.padding(horizontal = 30.dp),
      )

      Spacer(modifier = Modifier.height(53.dp))

      Text(
        text = stringResource(R.string.email),
        style = TextStyle(
          fontSize = 20.sp,
          fontWeight = FontWeight.Medium,
          color = Color.Black,
        ),
        modifier = Modifier.padding(horizontal = 30.dp),
      )

      Spacer(modifier = Modifier.height(12.dp))

      CustomTextField(
        value = email,
        onValueChange = { email = it },
        placeholder = stringResource(R.string.email_placeholder),
        enabled = uiState !is LoginUiState.Loading,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 30.dp),
      )

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = stringResource(R.string.password),
        style = TextStyle(
          fontSize = 20.sp,
          fontWeight = FontWeight.Medium,
          color = Color.Black,
        ),
        modifier = Modifier.padding(horizontal = 30.dp),
      )

      Spacer(modifier = Modifier.height(12.dp))

      CustomPasswordField(
        value = password,
        onValueChange = { password = it },
        passwordVisible = passwordVisible,
        onVisibilityChange = { passwordVisible = !passwordVisible },
        enabled = uiState !is LoginUiState.Loading,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 30.dp),
      )

      Spacer(modifier = Modifier.height(37.dp))

      CustomButton(
        text = stringResource(R.string.log_in),
        onClick = {
          onEvent(
            LoginEvent.OnLoginClick(
              gmail = email,
              password = password,
            ),
          )
        },
        enabled = uiState !is LoginUiState.Loading &&
            email.isNotBlank() &&
            password.isNotBlank(),
        isLoading = uiState is LoginUiState.Loading,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 82.dp)
          .height(45.dp),
      )

      Spacer(modifier = Modifier.height(38.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 49.dp),
        horizontalArrangement = Arrangement.Center,
      ) {
        Text(
          text = stringResource(R.string.dont_have_account) + " ",
          style = TextStyle(
            fontSize = 12.sp,
            fontWeight = FontWeight.Light,
            color = TextGray,
          ),
        )
        Text(
          text = stringResource(R.string.sign_up),
          style = TextStyle(
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = PrimaryBlue,
          ),
          modifier = Modifier.clickable { onNavigateToRegister() },
        )
      }

      Spacer(modifier = Modifier.height(40.dp))
    }
  }
}

@Composable
private fun CustomTextField(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  enabled: Boolean,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .height(45.dp)
      .clip(RoundedCornerShape(13.dp))
      .background(LightBlueBackground),
    contentAlignment = Alignment.CenterStart,
  ) {
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      enabled = enabled,
      textStyle = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Normal,
        color = TextBlue,
      ),
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
      cursorBrush = SolidColor(PrimaryBlue),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 13.dp),
      decorationBox = { innerTextField ->
        if (value.isEmpty()) {
          Text(
            text = placeholder,
            style = TextStyle(
              fontSize = 20.sp,
              fontWeight = FontWeight.Normal,
              color = TextBlue,
            ),
          )
        }
        innerTextField()
      },
    )
  }
}

@Composable
private fun CustomPasswordField(
  value: String,
  onValueChange: (String) -> Unit,
  passwordVisible: Boolean,
  onVisibilityChange: () -> Unit,
  enabled: Boolean,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .height(45.dp)
      .clip(RoundedCornerShape(13.dp))
      .background(LightBlueBackground),
    contentAlignment = Alignment.CenterStart,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 13.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        textStyle = TextStyle(
          fontSize = 20.sp,
          fontWeight = FontWeight.Normal,
          color = TextBlue,
        ),
        singleLine = true,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        cursorBrush = SolidColor(PrimaryBlue),
        modifier = Modifier.weight(1f),
      )

      Box(
        modifier = Modifier
          .size(20.dp)
          .clickable { onVisibilityChange() },
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (passwordVisible) "👁" else "👁",
          style = TextStyle(fontSize = 16.sp),
        )
      }
    }
  }
}

@Composable
private fun CustomButton(
  text: String,
  onClick: () -> Unit,
  enabled: Boolean,
  isLoading: Boolean,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    colors = ButtonDefaults.buttonColors(
      containerColor = PrimaryBlue,
      contentColor = Color.White,
      disabledContainerColor = PrimaryBlue.copy(alpha = 0.5f),
      disabledContentColor = Color.White.copy(alpha = 0.5f),
    ),
    shape = RoundedCornerShape(30.dp),
    modifier = modifier,
  ) {
    if (isLoading) {
      CircularProgressIndicator(
        color = Color.White,
        modifier = Modifier.size(24.dp),
      )
    } else {
      Text(
        text = text,
        style = TextStyle(
          fontSize = 24.sp,
          fontWeight = FontWeight.Medium,
        ),
      )
    }
  }
}
