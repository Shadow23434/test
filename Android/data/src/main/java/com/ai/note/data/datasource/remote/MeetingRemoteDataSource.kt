package com.ai.note.data.datasource.remote

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.mapper.either.RemoteErrorMapper
import com.ai.note.data.mapper.either.catchingApiException
import com.ai.note.data.remote.MeetingService
import com.ai.note.data.remote.request.AnalyzeMeetingRequestDto
import com.ai.note.data.remote.request.CreateMeetingRequestDto
import com.ai.note.data.remote.request.MarketInsightsRequestDto
import com.ai.note.data.remote.request.UpdateMeetingRequestDto
import com.ai.note.data.remote.response.AnalysisResponse
import com.ai.note.data.remote.response.BaseResponse
import com.ai.note.data.remote.response.MarketInsightsResponse
import com.ai.note.data.remote.response.MeetingListResponse
import com.ai.note.data.remote.response.MeetingResponse
import com.ai.note.data.remote.response.TranscribeResponse
import com.ai.note.domain.model.AppError.ApiException
import com.github.michaelbull.result.Result
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
 * Created by DucHH on 17/11/25
 */

interface MeetingRemoteDataSource {
  suspend fun listMeetings(
    page: Int,
    pageSize: Int,
    query: String?,
  ): Result<MeetingListResponse, ApiException>

  suspend fun getMeetingById(meetingId: String): Result<BaseResponse<MeetingResponse>, ApiException>

  suspend fun createMeeting(
    request: CreateMeetingRequestDto,
  ): Result<BaseResponse<MeetingResponse>, ApiException>

  suspend fun updateMeeting(
    meetingId: String,
    request: UpdateMeetingRequestDto,
  ): Result<BaseResponse<MeetingResponse>, ApiException>

  suspend fun deleteMeeting(meetingId: String): Result<BaseResponse<MeetingResponse>, ApiException>

  suspend fun getMarketInsights(
    meetingId: String,
    request: MarketInsightsRequestDto,
  ): Result<BaseResponse<MarketInsightsResponse>, ApiException>

  suspend fun analyzeAndSummarizeMeeting(
    meetingId: String,
    request: AnalyzeMeetingRequestDto,
  ): Result<BaseResponse<AnalysisResponse>, ApiException>

  suspend fun transcribeAudio(
    meetingId: String,
    audioPart: okhttp3.MultipartBody.Part,
  ): Result<BaseResponse<TranscribeResponse>, ApiException>
}

internal class MeetingRemoteDataSourceImpl @Inject constructor(
  private val remoteErrorMapper: RemoteErrorMapper,
  private val coroutineDispatchers: AppCoroutineDispatchers,
  private val meetingService: MeetingService,
) : MeetingRemoteDataSource {

  override suspend fun listMeetings(
    page: Int,
    pageSize: Int,
    query: String?,
  ): Result<MeetingListResponse, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        meetingService.listMeetings(
          page = page,
          pageSize = pageSize,
          query = query,
        )
      }
    }

  override suspend fun getMeetingById(meetingId: String): Result<BaseResponse<MeetingResponse>, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        meetingService.getMeetingById(meetingId)
      }
    }

  override suspend fun createMeeting(
    request: CreateMeetingRequestDto,
  ): Result<BaseResponse<MeetingResponse>, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        meetingService.createMeeting(request)
      }
    }

  override suspend fun updateMeeting(
    meetingId: String,
    request: UpdateMeetingRequestDto,
  ): Result<BaseResponse<MeetingResponse>, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        meetingService.updateMeeting(meetingId, request)
      }
    }

  override suspend fun deleteMeeting(meetingId: String): Result<BaseResponse<MeetingResponse>, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        meetingService.deleteMeeting(meetingId)
      }
    }

  override suspend fun getMarketInsights(
    meetingId: String,
    request: MarketInsightsRequestDto,
  ): Result<BaseResponse<MarketInsightsResponse>, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        meetingService.getMarketInsights(meetingId, request)
      }
    }

  override suspend fun analyzeAndSummarizeMeeting(
    meetingId: String,
    request: AnalyzeMeetingRequestDto,
  ): Result<BaseResponse<AnalysisResponse>, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        meetingService.analyzeAndSummarizeMeeting(meetingId, request)
      }
    }

  override suspend fun transcribeAudio(
    meetingId: String,
    audioPart: okhttp3.MultipartBody.Part,
  ): Result<BaseResponse<TranscribeResponse>, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        meetingService.transcribeAudio(meetingId, audioPart)
      }
    }
}
