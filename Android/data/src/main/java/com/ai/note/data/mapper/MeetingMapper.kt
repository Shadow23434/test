package com.ai.note.data.mapper

import com.ai.note.data.remote.request.AnalyzeMeetingRequestDto
import com.ai.note.data.remote.request.CreateMeetingRequestDto
import com.ai.note.data.remote.request.MarketInsightsRequestDto
import com.ai.note.data.remote.request.UpdateMeetingRequestDto
import com.ai.note.data.remote.response.AnalysisData
import com.ai.note.data.remote.response.AnalysisResponse
import com.ai.note.data.remote.response.MarketInsightsResponse
import com.ai.note.data.remote.response.MeetingListResponse
import com.ai.note.data.remote.response.MeetingResponse
import com.ai.note.data.remote.response.PaginationResponse
import com.ai.note.domain.model.Meeting
import com.ai.note.domain.model.MeetingAnalysis
import com.ai.note.domain.model.MeetingList
import com.ai.note.domain.model.Pagination
import com.ai.note.domain.model.request.AnalyzeMeetingRequest
import com.ai.note.domain.model.request.CreateMeetingRequest
import com.ai.note.domain.model.request.MarketInsightsRequest
import com.ai.note.domain.model.request.UpdateMeetingRequest

/*
 * Created by DucHH on 17/11/25
 */

fun MeetingResponse.toMeetingDomain() = Meeting(
  meetingId = meetingId,
  userId = userId,
  meetingDate = meetingDate,
  filePath = filePath,
  description = description,
  title = title,
  createdAt = createdAt,
  updatedAt = updatedAt,
)

fun PaginationResponse.toPaginationDomain() = Pagination(
  page = page,
  pageSize = pageSize,
  total = total,
)

fun MeetingListResponse.toMeetingListDomain() = MeetingList(
  meetings = data.map { it.toMeetingDomain() },
  pagination = pagination.toPaginationDomain(),
)

fun AnalysisData.toAnalysisDataDomain() = com.ai.note.domain.model.AnalysisData(
  summary = summary,
  title = title,
)

fun AnalysisResponse.toMeetingAnalysisDomain() = MeetingAnalysis(
  analysis = analysis.toAnalysisDataDomain(),
  meeting = meeting.toMeetingDomain(),
)

fun CreateMeetingRequest.toCreateMeetingData() = CreateMeetingRequestDto(
  meetingDate = meetingDate,
  filePath = filePath,
  description = description,
  title = title,
)

fun UpdateMeetingRequest.toUpdateMeetingData() = UpdateMeetingRequestDto(
  meetingDate = meetingDate,
  filePath = filePath,
  description = description,
  title = title,
)

fun AnalyzeMeetingRequest.toAnalyzeMeetingData() = AnalyzeMeetingRequestDto(
  transcript = transcript,
  languageCode = languageCode,
  options = options,
)

fun MarketInsightsRequest.toMarketInsightsData() = MarketInsightsRequestDto(
  query = query,
)

fun MarketInsightsResponse.toMarketInsightsDomain() =
  com.ai.note.domain.model.MarketInsights(
    query = query,
    insights = insights,
    meetingId = meetingId,
    generatedAt = generatedAt,
  )

