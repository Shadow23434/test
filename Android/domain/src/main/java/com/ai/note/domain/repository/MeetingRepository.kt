package com.ai.note.domain.repository

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.MarketInsights
import com.ai.note.domain.model.Meeting
import com.ai.note.domain.model.MeetingAnalysis
import com.ai.note.domain.model.MeetingList
import com.ai.note.domain.model.request.AnalyzeMeetingRequest
import com.ai.note.domain.model.request.CreateMeetingRequest
import com.ai.note.domain.model.request.MarketInsightsRequest
import com.ai.note.domain.model.request.UpdateMeetingRequest
import com.github.michaelbull.result.Result

/*
 * Created by DucHH on 17/11/25
 */
interface MeetingRepository {
  suspend fun listMeetings(
    page: Int,
    pageSize: Int,
    query: String?,
  ): Result<MeetingList, AppError>

  suspend fun getMeetingById(meetingId: String): Result<Meeting, AppError>

  suspend fun createMeeting(request: CreateMeetingRequest): Result<Meeting, AppError>

  suspend fun updateMeeting(
    meetingId: String,
    request: UpdateMeetingRequest,
  ): Result<Meeting, AppError>

  suspend fun deleteMeeting(meetingId: String): Result<Meeting, AppError>

  suspend fun getMarketInsights(
    meetingId: String,
    request: MarketInsightsRequest,
  ): Result<MarketInsights, AppError>

  suspend fun analyzeAndSummarizeMeeting(
    meetingId: String,
    request: AnalyzeMeetingRequest,
  ): Result<MeetingAnalysis, AppError>

  suspend fun transcribeAudio(
    meetingId: String,
    audioFile: java.io.File,
  ): Result<String, AppError>
}
