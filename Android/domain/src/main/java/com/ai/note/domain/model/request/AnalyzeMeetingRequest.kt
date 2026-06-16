package com.ai.note.domain.model.request

/*
 * Created by DucHH on 17/11/25
 */

data class AnalyzeMeetingRequest(
  val transcript: String,
  val languageCode: String? = null,
  val options: Map<String, Any>? = null,
)

