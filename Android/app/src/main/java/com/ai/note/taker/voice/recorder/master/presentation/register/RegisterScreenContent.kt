package com.ai.note.taker.voice.recorder.master.presentation.register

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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ai.note.taker.voice.recorder.master.presentation.theme.LightBlueBackground
import com.ai.note.taker.voice.recorder.master.presentation.theme.LightBlueCircle
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue
import com.ai.note.taker.voice.recorder.master.presentation.theme.TextBlue
import com.ai.note.taker.voice.recorder.master.presentation.theme.TextGray
import com.ai.note.taker.voice.recorder.master.presentation.theme.WhiteBackground

/*
 * Created by DucHH on 17/11/25
 */


@Composable
fun RegisterScreenContent(
  uiState: RegisterUiState,
  onEvent: (RegisterEvent) -> Unit,
  onNavigateToLogin: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var fullName by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var mobileNumber by remember { mutableStateOf("") }
  var dateOfBirth by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  
  // Validation error states
  var fullNameError by remember { mutableStateOf<String?>(null) }
  var passwordError by remember { mutableStateOf<String?>(null) }
  var emailError by remember { mutableStateOf<String?>(null) }
  var phoneError by remember { mutableStateOf<String?>(null) }
  var dateError by remember { mutableStateOf<String?>(null) }

  val snackbarHostState = remember { SnackbarHostState() }
  
  // Validation functions
  fun validateFullName(name: String): String? {
    return when {
      name.isBlank() -> "Họ và tên không được để trống"
      name.length < 2 -> "Họ và tên phải có ít nhất 2 ký tự"
      else -> null
    }
  }

  fun validateEmail(emailValue: String): String? {
    val emailPattern = android.util.Patterns.EMAIL_ADDRESS
    return when {
      emailValue.isBlank() -> "Email không được để trống"
      !emailPattern.matcher(emailValue).matches() -> "Vui lòng nhập email hợp lệ"
      else -> null
    }
  }

  fun validatePassword(passwordValue: String): String? {
    return when {
      passwordValue.isBlank() -> "Mật khẩu không được để trống"
      passwordValue.length < 8 -> "Mật khẩu phải có ít nhất 8 ký tự"
      else -> null
    }
  }

  fun validatePhone(phone: String): String? {
    if (phone.isBlank()) return null // Phone is optional
    val phonePattern = "^[+]?[0-9]{9,15}$".toRegex()
    return if (!phone.replace(" ", "").matches(phonePattern)) {
      "Vui lòng nhập số điện thoại hợp lệ"
    } else null
  }
  
  fun validateDate(date: String): String? {
    if (date.isBlank()) return null // Date is optional

    // Check format first
    val datePattern = "^\\d{1,2}\\s*/\\s*\\d{1,2}\\s*/\\s*\\d{4}$".toRegex()
    if (!date.matches(datePattern)) {
      return "Vui lòng nhập theo định dạng: DD / MM / YYYY"
    }

    // Parse the date components
    val parts = date.split("/").map { it.trim() }
    if (parts.size != 3) {
      return "Vui lòng nhập theo định dạng: DD / MM / YYYY"
    }

    val day = parts[0].toIntOrNull()
    val month = parts[1].toIntOrNull()
    val year = parts[2].toIntOrNull()

    if (day == null || month == null || year == null) {
      return "Ngày tháng năm phải là số"
    }

    // Validate month (1-12)
    if (month !in 1..12) {
      return "Tháng phải từ 1 đến 12"
    }

    // Get current year
    val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)

    // Validate year (must be <= current year)
    if (year > currentYear) {
      return "Năm sinh không được lớn hơn năm hiện tại"
    }

    // Validate year is reasonable (e.g., not before 1900)
    if (year < 1900) {
      return "Năm sinh không hợp lệ"
    }

    // Get days in month
    val daysInMonth = when (month) {
      1, 3, 5, 7, 8, 10, 12 -> 31
      4, 6, 9, 11 -> 30
      2 -> {
        // Check for leap year
        if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) {
          29
        } else {
          28
        }
      }
      else -> 31
    }

    // Validate day
    if (day !in 1..daysInMonth) {
      return "Ngày phải từ 1 đến $daysInMonth cho tháng $month"
    }

    return null
  }
  
  fun validateAll(): Boolean {
    fullNameError = validateFullName(fullName)
    emailError = validateEmail(email)
    passwordError = validatePassword(password)
    phoneError = validatePhone(mobileNumber)
    dateError = validateDate(dateOfBirth)
    return fullNameError == null && emailError == null && passwordError == null && 
           phoneError == null && dateError == null
  }

  LaunchedEffect(uiState) {
    when (uiState) {
      is RegisterUiState.Success -> {
        snackbarHostState.showSnackbar(uiState.message)
        onEvent(RegisterEvent.OnResetState)
        onNavigateToLogin()
      }
      is RegisterUiState.Error -> {
        snackbarHostState.showSnackbar(uiState.message)
        onEvent(RegisterEvent.OnResetState)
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
        text = "New Account",
        style = TextStyle(
          fontSize = 24.sp,
          fontWeight = FontWeight.SemiBold,
          color = PrimaryBlue,
        ),
        modifier = Modifier.align(Alignment.CenterHorizontally),
      )

      Spacer(modifier = Modifier.height(36.dp))

      Text(
        text = "Full name",
        style = TextStyle(
          fontSize = 20.sp,
          fontWeight = FontWeight.Medium,
          color = Color.Black,
        ),
        modifier = Modifier.padding(horizontal = 30.dp),
      )

      Spacer(modifier = Modifier.height(12.dp))

      CustomTextField(
        value = fullName,
        onValueChange = { 
          fullName = it
          fullNameError = validateFullName(it)
        },
        placeholder = "Your full name",
        enabled = uiState !is RegisterUiState.Loading,
        isError = fullNameError != null,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 30.dp),
      )
      
      fullNameError?.let { error ->
        Text(
          text = error,
          style = TextStyle(fontSize = 12.sp, color = Color.Red),
          modifier = Modifier.padding(horizontal = 30.dp, vertical = 4.dp),
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "Password",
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
        onValueChange = { 
          password = it
          passwordError = validatePassword(it)
        },
        passwordVisible = passwordVisible,
        onVisibilityChange = { passwordVisible = !passwordVisible },
        enabled = uiState !is RegisterUiState.Loading,
        isError = passwordError != null,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 30.dp),
      )
      
      passwordError?.let { error ->
        Text(
          text = error,
          style = TextStyle(fontSize = 12.sp, color = Color.Red),
          modifier = Modifier.padding(horizontal = 30.dp, vertical = 4.dp),
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "Email",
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
        onValueChange = { 
          email = it
          emailError = validateEmail(it)
        },
        placeholder = "example@example.com",
        keyboardType = KeyboardType.Email,
        enabled = uiState !is RegisterUiState.Loading,
        isError = emailError != null,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 30.dp),
      )
      
      emailError?.let { error ->
        Text(
          text = error,
          style = TextStyle(fontSize = 12.sp, color = Color.Red),
          modifier = Modifier.padding(horizontal = 30.dp, vertical = 4.dp),
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "Mobile Number",
        style = TextStyle(
          fontSize = 20.sp,
          fontWeight = FontWeight.Medium,
          color = Color.Black,
        ),
        modifier = Modifier.padding(horizontal = 30.dp),
      )

      Spacer(modifier = Modifier.height(12.dp))

      CustomTextField(
        value = mobileNumber,
        onValueChange = { 
          mobileNumber = it
          phoneError = validatePhone(it)
        },
        placeholder = "+1 234 567 890",
        keyboardType = KeyboardType.Phone,
        enabled = uiState !is RegisterUiState.Loading,
        isError = phoneError != null,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 30.dp),
      )
      
      phoneError?.let { error ->
        Text(
          text = error,
          style = TextStyle(fontSize = 12.sp, color = Color.Red),
          modifier = Modifier.padding(horizontal = 30.dp, vertical = 4.dp),
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "Date of birth",
        style = TextStyle(
          fontSize = 20.sp,
          fontWeight = FontWeight.Medium,
          color = Color.Black,
        ),
        modifier = Modifier.padding(horizontal = 50.dp),
      )

      Spacer(modifier = Modifier.height(12.dp))

      CustomTextField(
        value = dateOfBirth,
        onValueChange = { 
          dateOfBirth = it
          dateError = validateDate(it)
        },
        placeholder = "DD / MM /YYY",
        enabled = uiState !is RegisterUiState.Loading,
        isError = dateError != null,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 50.dp),
      )
      
      dateError?.let { error ->
        Text(
          text = error,
          style = TextStyle(fontSize = 12.sp, color = Color.Red),
          modifier = Modifier.padding(horizontal = 50.dp, vertical = 4.dp),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      CustomButton(
        text = "Sign Up",
        onClick = {
          if (validateAll()) {
            onEvent(
              RegisterEvent.OnRegisterClick(
                gmail = email,
                password = password,
                fullName = fullName,
                phone = mobileNumber,
                date = dateOfBirth,
              ),
            )
          }
        },
        enabled = uiState !is RegisterUiState.Loading &&
          email.isNotBlank() &&
          password.isNotBlank() &&
          fullName.isNotBlank(),
        isLoading = uiState is RegisterUiState.Loading,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 76.dp)
          .height(45.dp),
      )

      Spacer(modifier = Modifier.height(38.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 43.dp),
        horizontalArrangement = Arrangement.Center,
      ) {
        Text(
          text = "already have an account? ",
          style = TextStyle(
            fontSize = 12.sp,
            fontWeight = FontWeight.Light,
            color = TextGray,
          ),
        )
        Text(
          text = "Log in",
          style = TextStyle(
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = PrimaryBlue,
          ),
          modifier = Modifier.clickable { onNavigateToLogin() },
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
  keyboardType: KeyboardType = KeyboardType.Text,
  isError: Boolean = false,
) {
  Box(
    modifier = modifier
      .height(45.dp)
      .clip(RoundedCornerShape(13.dp))
      .background(if (isError) Color.Red.copy(alpha = 0.1f) else LightBlueBackground)
      .then(
        if (isError) Modifier.background(
          color = Color.Transparent,
          shape = RoundedCornerShape(13.dp)
        ) else Modifier
      ),
    contentAlignment = Alignment.CenterStart,
  ) {
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      enabled = enabled,
      textStyle = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Normal,
        color = if (isError) Color.Red else TextBlue,
      ),
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
      cursorBrush = SolidColor(if (isError) Color.Red else PrimaryBlue),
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
              color = if (isError) Color.Red.copy(alpha = 0.5f) else TextBlue,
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
  isError: Boolean = false,
) {
  Box(
    modifier = modifier
      .height(45.dp)
      .clip(RoundedCornerShape(13.dp))
      .background(if (isError) Color.Red.copy(alpha = 0.1f) else LightBlueBackground),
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
          color = if (isError) Color.Red else TextBlue,
        ),
        singleLine = true,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        cursorBrush = SolidColor(if (isError) Color.Red else PrimaryBlue),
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

@Composable
private fun SocialButton(
  icon: String,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .size(40.dp)
      .clip(CircleShape)
      .background(LightBlueCircle)
      .clickable { onClick() },
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = icon,
      style = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = if (icon == "🍎") Color.Black else PrimaryBlue,
      ),
    )
  }
}
