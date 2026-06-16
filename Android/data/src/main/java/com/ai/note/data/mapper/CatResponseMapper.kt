package com.ai.note.data.mapper

import com.ai.note.data.remote.response.CatResponse
import com.ai.note.domain.model.Cat

fun CatResponse.toCatDomain(): Cat = Cat(
  id = id,
  url = image?.urlImage ?: "",
  name = name,
  description = description,
  origin = origin,
)
