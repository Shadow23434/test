package com.ai.note.taker.voice.recorder.master.presentation.settings

/*
 * Created by DucHH on 18/11/25
 */

data class SettingsUiState(
  val userName: String = "",
  val userEmail: String = "",
  val appVersion: String = "1.0.0",
  val notificationEnabled: Boolean = false,
  val isLoading: Boolean = false,
)

sealed interface SettingsEvent {
  data object OnConnectCalendarClick : SettingsEvent
  data object OnBotConfigurationClick : SettingsEvent
  data object OnTrashClick : SettingsEvent
  data class OnNotificationToggle(val enabled: Boolean) : SettingsEvent
  data object OnGiveFeedbackClick : SettingsEvent
  data object OnRateAppClick : SettingsEvent
  data object OnShareAppClick : SettingsEvent
  data object OnPrivacyPolicyClick : SettingsEvent
  data object OnTermsOfServiceClick : SettingsEvent
  data object OnLogoutClick : SettingsEvent
  data object OnDeleteAccountClick : SettingsEvent
}

