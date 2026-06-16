package com.ai.note.taker.voice.recorder.master.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.note.domain.repository.LocalPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber

/*
 * Created by DucHH on 18/11/25
 */

sealed interface SplashDestination {
  data object None : SplashDestination
  data object Login : SplashDestination
  data object Home : SplashDestination
}

@HiltViewModel
class SplashScreenViewModel @Inject constructor(
  private val localPreferencesRepository: LocalPreferencesRepository,
) : ViewModel() {

  private val _destination = MutableStateFlow<SplashDestination>(SplashDestination.None)
  val destination: StateFlow<SplashDestination> = _destination.asStateFlow()

  init {
    checkAuthentication()
  }

  private fun checkAuthentication() {
    viewModelScope.launch {
      // Show splash for at least 1 second for better UX
      delay(1000)

      val accessToken = localPreferencesRepository.accessToken.first()

      if (accessToken.isNotBlank()) {
        Timber.tag("SplashVM").d("Token found, navigating to Home")
        _destination.value = SplashDestination.Home
      } else {
        Timber.tag("SplashVM").d("No token found, navigating to Login")
        _destination.value = SplashDestination.Login
      }
    }
  }
}
