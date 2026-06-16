package com.ai.note.domain.model

/*
 * Created by DucHH on 29/11/25
 */

data class MarketInsights(
  val query: String,
  val insights: String,
  val meetingId: String,
  val generatedAt: String,
)
