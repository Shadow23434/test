package com.ai.note.data.mapper

import com.ai.note.data.LocalPreferences
import com.ai.note.data.database.FavoriteCatEntity
import com.ai.note.domain.model.Cat
import com.ai.note.domain.model.Person
import kotlinx.datetime.Clock

fun FavoriteCatEntity.toCatDomain(): Cat = Cat(
  id = id,
  url = url,
  name = name,
  description = description,
  origin = origin,
)

fun Cat.toFavoriteCatEntity(): FavoriteCatEntity = FavoriteCatEntity(
  id = id,
  url = url,
  name = name,
  description = description,
  origin = origin,
  createdAt = Clock.System.now(),
)

fun LocalPreferences.PersonEntity.toPersonDomain(): Person = Person(name = name, age = age)
