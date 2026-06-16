package com.ai.note.data.mapper

import com.ai.note.data.LocalPreferences
import com.ai.note.data.copy
import com.ai.note.data.remote.response.UserProfileResponse
import com.ai.note.domain.model.User

/*
 * Created by DucHH on 21/11/25
 */

fun UserProfileResponse.toUserDomain(): User {
  return User(
    userId = userId,
    gmail = gmail,
    fullName = fullName,
    phone = phone,
    date = date,
  )
}

fun LocalPreferences.UserProfileEntity.toUserDomain(): User {
  return User(
    userId = userId,
    gmail = gmail,
    fullName = fullName,
    phone = phone,
    date = date,
  )
}

fun User.toUserProfileEntity(): LocalPreferences.UserProfileEntity {
  return LocalPreferences.UserProfileEntity.getDefaultInstance().copy {
    this.userId = this@toUserProfileEntity.userId
    this.gmail = this@toUserProfileEntity.gmail
    this.fullName = this@toUserProfileEntity.fullName
    this.phone = this@toUserProfileEntity.phone ?: ""
    this.date = this@toUserProfileEntity.date ?: ""
  }
}

