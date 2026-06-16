package com.ai.note.data.repository

import androidx.datastore.core.DataStore
import com.ai.note.core.dispatcher.AppCoroutineScope
import com.ai.note.core.dispatcher.WHILE_UI_SUBSCRIBED
import com.ai.note.data.LocalPreferences
import com.ai.note.data.copy
import com.ai.note.data.mapper.toPersonDomain
import com.ai.note.data.mapper.toUserDomain
import com.ai.note.data.mapper.toUserProfileEntity
import com.ai.note.domain.model.Person
import com.ai.note.domain.model.User
import com.ai.note.domain.repository.LocalPreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LocalPreferencesRepositoryImpl @Inject constructor(
  private val localePreferencesStore: DataStore<LocalPreferences>,
  private val appCoroutineScope: AppCoroutineScope,
) : LocalPreferencesRepository {
  override val switch: StateFlow<Boolean>
    get() = localePreferencesStore.data.map {
      it.switch
    }.stateIn(
      scope = appCoroutineScope,
      started = WHILE_UI_SUBSCRIBED,
      initialValue = true,
    )

  override val person: StateFlow<Person>
    get() = localePreferencesStore.data.map {
      it.personEntity.toPersonDomain()
    }.stateIn(
      scope = appCoroutineScope,
      started = SharingStarted.Lazily,
      initialValue = Person.EMPTY,
    )

  override val accessToken: Flow<String>
    get() = localePreferencesStore
      .data
      .map { it.accessToken }

  override val refreshToken: Flow<String>
    get() = localePreferencesStore
      .data
      .map { it.refreshToken }

  override val userProfile: Flow<User?>
    get() = localePreferencesStore
      .data
      .map { prefs ->
        if (prefs.hasUserProfile() && prefs.userProfile.userId.isNotEmpty()) {
          prefs.userProfile.toUserDomain()
        } else {
          null
        }
      }

  override fun getUserId(): Flow<String> {
    return localePreferencesStore
      .data
      .map { it.userProfile.userId }
  }

  override fun updateSwitch(value: Boolean) {
    appCoroutineScope.launch {
      localePreferencesStore.updateData {
        it.copy {
          this.switch = value
        }
      }
    }
  }

  override fun updatePerson(person: Person) {
    appCoroutineScope.launch {
      localePreferencesStore.updateData {
        it.copy {
          this.personEntity = LocalPreferences.PersonEntity.getDefaultInstance().copy {
            this.name = person.name
            this.age = person.age
          }
        }
      }
    }
  }

  override suspend fun saveAccessToken(token: String): Job = appCoroutineScope.launch {
    localePreferencesStore.updateData {
      it.copy {
        this.accessToken = token
      }
    }
  }

  override suspend fun saveRefreshToken(token: String): Job = appCoroutineScope.launch {
    localePreferencesStore.updateData {
      it.copy {
        this.refreshToken = token
      }
    }
  }

  override suspend fun saveUserProfile(user: User): Job = appCoroutineScope.launch {
    localePreferencesStore.updateData {
      it.copy {
        this.userProfile = user.toUserProfileEntity()
      }
    }
  }

  override suspend fun clearUserProfile(): Job = appCoroutineScope.launch {
    localePreferencesStore.updateData {
      it.copy {
        this.userProfile = LocalPreferences.UserProfileEntity.getDefaultInstance()
        this.accessToken = ""
        this.refreshToken = ""
      }
    }
  }
}
