package com.ai.note.domain.model

/*
 * Created by DucHH on 17/11/25
 */

data class MeetingAnalysis(
  val analysis: AnalysisData,
  val meeting: Meeting,
)

data class AnalysisData(
  val summary: String?,
  val title: String?,
)

