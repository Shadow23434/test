package com.ai.note.taker.voice.recorder.master.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.note.domain.repository.LocalPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber

/*
 * Created by DucHH on 18/11/25
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
  private val localPreferencesRepository: LocalPreferencesRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(SettingsUiState())
  val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

  init {
    loadUserInfo()
  }

  fun onEvent(event: SettingsEvent) {
    when (event) {
      SettingsEvent.OnConnectCalendarClick -> {
        Timber.tag("SettingsVM").d("Connect calendar clicked")
      }
      SettingsEvent.OnBotConfigurationClick -> {
        Timber.tag("SettingsVM").d("Bot configuration clicked")
      }
      SettingsEvent.OnTrashClick -> {
        Timber.tag("SettingsVM").d("Trash clicked")
      }
      is SettingsEvent.OnNotificationToggle -> {
        _uiState.value = _uiState.value.copy(notificationEnabled = event.enabled)
        Timber.tag("SettingsVM").d("Notification toggled: ${event.enabled}")
      }
      SettingsEvent.OnGiveFeedbackClick -> {
        Timber.tag("SettingsVM").d("Give feedback clicked")
      }
      SettingsEvent.OnRateAppClick -> {
        Timber.tag("SettingsVM").d("Rate app clicked")
      }
      SettingsEvent.OnShareAppClick -> {
        Timber.tag("SettingsVM").d("Share app clicked")
      }
      SettingsEvent.OnPrivacyPolicyClick -> {
        Timber.tag("SettingsVM").d("Privacy policy clicked")
      }
      SettingsEvent.OnTermsOfServiceClick -> {
        Timber.tag("SettingsVM").d("Terms of service clicked")
      }
      SettingsEvent.OnLogoutClick -> {
        logout()
      }
      SettingsEvent.OnDeleteAccountClick -> {
        Timber.tag("SettingsVM").d("Delete account clicked")
      }
    }
  }

  private fun loadUserInfo() {
    viewModelScope.launch {
      val userProfile = localPreferencesRepository.userProfile.first()
      
      if (userProfile != null) {
        _uiState.value = _uiState.value.copy(
          userName = userProfile.fullName,
          userEmail = userProfile.gmail,
        )
        Timber.tag("SettingsVM").d("Loaded user: ${userProfile.fullName}, ${userProfile.gmail}")
      } else {
        Timber.tag("SettingsVM").w("No user profile found")
        _uiState.value = _uiState.value.copy(
          userName = "Guest",
          userEmail = "No email",
        )
      }
    }
  }

  private fun logout() {
    viewModelScope.launch {
      localPreferencesRepository.clearUserProfile().join()
      Timber.tag("SettingsVM").d("Logged out successfully")
    }
  }
}

