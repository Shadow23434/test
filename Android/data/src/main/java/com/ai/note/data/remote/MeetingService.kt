package com.ai.note.data.remote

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
import retrofit2.Retrofit
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/*
 * Created by DucHH on 17/11/25
 */
interface MeetingService {
  @GET("/api/meetings")
  suspend fun listMeetings(
    @Query("page") page: Int = 1,
    @Query("pageSize") pageSize: Int = 20,
    @Query("q") query: String? = null,
  ): MeetingListResponse

  @GET("/api/meetings/{id}")
  suspend fun getMeetingById(
    @Path("id") meetingId: String,
  ): BaseResponse<MeetingResponse>

  @POST("/api/meetings")
  suspend fun createMeeting(
    @Body request: CreateMeetingRequestDto,
  ): BaseResponse<MeetingResponse>

  @PUT("/api/meetings/{id}")
  suspend fun updateMeeting(
    @Path("id") meetingId: String,
    @Body request: UpdateMeetingRequestDto,
  ): BaseResponse<MeetingResponse>

  @DELETE("/api/meetings/{id}")
  suspend fun deleteMeeting(
    @Path("id") meetingId: String,
  ): BaseResponse<MeetingResponse>

  @POST("/api/meetings/{id}/insights")
  suspend fun getMarketInsights(
    @Path("id") meetingId: String,
    @Body request: MarketInsightsRequestDto,
  ): BaseResponse<MarketInsightsResponse>

  @POST("/api/meetings/{id}/analyze")
  suspend fun analyzeAndSummarizeMeeting(
    @Path("id") meetingId: String,
    @Body request: AnalyzeMeetingRequestDto,
  ): BaseResponse<AnalysisResponse>

  @Multipart
  @POST("/api/meetings/{id}/transcribe")
  suspend fun transcribeAudio(
    @Path("id") meetingId: String,
    @Part audio: okhttp3.MultipartBody.Part,
  ): BaseResponse<TranscribeResponse>

  companion object {
    operator fun invoke(retrofit: Retrofit): MeetingService = retrofit.create()
  }
}
