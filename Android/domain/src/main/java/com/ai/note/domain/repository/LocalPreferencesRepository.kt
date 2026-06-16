package com.ai.note.domain.repository

import com.ai.note.domain.model.Person
import com.ai.note.domain.model.User
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface LocalPreferencesRepository {
  val switch: StateFlow<Boolean>
  val person: StateFlow<Person>
  val accessToken: Flow<String>
  val refreshToken: Flow<String>
  val userProfile: Flow<User?>

  fun updateSwitch(value: Boolean)
  fun updatePerson(person: Person)
  suspend fun saveAccessToken(token: String): Job
  suspend fun saveRefreshToken(token: String): Job
  suspend fun saveUserProfile(user: User): Job
  suspend fun clearUserProfile(): Job
  fun getUserId(): Flow<String>
}
