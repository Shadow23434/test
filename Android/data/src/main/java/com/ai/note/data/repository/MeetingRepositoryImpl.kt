package com.ai.note.data.repository

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.datasource.remote.MeetingRemoteDataSource
import com.ai.note.data.mapper.toAnalyzeMeetingData
import com.ai.note.data.mapper.toCreateMeetingData
import com.ai.note.data.mapper.toMarketInsightsData
import com.ai.note.data.mapper.toMarketInsightsDomain
import com.ai.note.data.mapper.toMeetingAnalysisDomain
import com.ai.note.data.mapper.toMeetingDomain
import com.ai.note.data.mapper.toMeetingListDomain
import com.ai.note.data.mapper.toUpdateMeetingData
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.MarketInsights
import com.ai.note.domain.model.Meeting
import com.ai.note.domain.model.MeetingAnalysis
import com.ai.note.domain.model.MeetingList
import com.ai.note.domain.model.request.AnalyzeMeetingRequest
import com.ai.note.domain.model.request.CreateMeetingRequest
import com.ai.note.domain.model.request.MarketInsightsRequest
import com.ai.note.domain.model.request.UpdateMeetingRequest
import com.ai.note.domain.repository.MeetingRepository
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import okhttp3.MediaType.Companion.toMediaTypeOrNull

/*
 * Created by DucHH on 17/11/25
 */

internal class MeetingRepositoryImpl @Inject constructor(
  private val appCoroutineDispatchers: AppCoroutineDispatchers,
  private val meetingRemoteDataSource: MeetingRemoteDataSource,
) : MeetingRepository {

  override suspend fun listMeetings(
    page: Int,
    pageSize: Int,
    query: String?,
  ): Result<MeetingList, AppError> =
    withContext(appCoroutineDispatchers.io) {
      meetingRemoteDataSource.listMeetings(
        page = page,
        pageSize = pageSize,
        query = query,
      ).map { it.toMeetingListDomain() }
    }

  override suspend fun getMeetingById(meetingId: String): Result<Meeting, AppError> =
    withContext(appCoroutineDispatchers.io) {
      meetingRemoteDataSource.getMeetingById(meetingId).map { it.data.toMeetingDomain() }
    }

  override suspend fun createMeeting(request: CreateMeetingRequest): Result<Meeting, AppError> =
    withContext(appCoroutineDispatchers.io) {
      meetingRemoteDataSource.createMeeting(request.toCreateMeetingData())
        .map { it.data.toMeetingDomain() }
    }

  override suspend fun updateMeeting(
    meetingId: String,
    request: UpdateMeetingRequest,
  ): Result<Meeting, AppError> =
    withContext(appCoroutineDispatchers.io) {
      meetingRemoteDataSource.updateMeeting(meetingId, request.toUpdateMeetingData())
        .map { it.data.toMeetingDomain() }
    }

  override suspend fun deleteMeeting(meetingId: String): Result<Meeting, AppError> =
    withContext(appCoroutineDispatchers.io) {
      meetingRemoteDataSource.deleteMeeting(meetingId).map { it.data.toMeetingDomain() }
    }

  override suspend fun getMarketInsights(
    meetingId: String,
    request: MarketInsightsRequest,
  ): Result<MarketInsights, AppError> =
    withContext(appCoroutineDispatchers.io) {
      meetingRemoteDataSource.getMarketInsights(meetingId, request.toMarketInsightsData())
        .map { it.data.toMarketInsightsDomain() }
    }

  override suspend fun analyzeAndSummarizeMeeting(
    meetingId: String,
    request: AnalyzeMeetingRequest,
  ): Result<MeetingAnalysis, AppError> =
    withContext(appCoroutineDispatchers.io) {
      meetingRemoteDataSource.analyzeAndSummarizeMeeting(meetingId, request.toAnalyzeMeetingData())
        .map { it.data.toMeetingAnalysisDomain() }
    }

  override suspend fun transcribeAudio(
    meetingId: String,
    audioFile: java.io.File,
  ): Result<String, AppError> =
    withContext(appCoroutineDispatchers.io) {
      val requestBody = okhttp3.RequestBody.create(
          "audio/*".toMediaTypeOrNull(),
          audioFile,
      )
      val audioPart = okhttp3.MultipartBody.Part.createFormData(
          "audio",
          audioFile.name,
          requestBody,
      )
      meetingRemoteDataSource.transcribeAudio(meetingId, audioPart)
        .map { it.data.transcript }
    }
}
