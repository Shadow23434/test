package com.ai.note.data.remote

import com.ai.note.data.remote.request.LoginRequestDto
import com.ai.note.data.remote.request.RefreshTokenRequestDto
import com.ai.note.data.remote.request.RegisterRequestDto
import com.ai.note.data.remote.response.BaseResponse
import com.ai.note.data.remote.response.LoginResponse
import com.ai.note.data.remote.response.RefreshTokenResponse
import com.ai.note.data.remote.response.RegisterResponse
import com.ai.note.data.remote.response.UserProfileDataResponse
import retrofit2.Retrofit
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/*
 * Created by DucHH on 17/11/25
 */
interface AuthService {
  @POST("/api/auth/login")
  suspend fun login(@Body request: LoginRequestDto): BaseResponse<LoginResponse>

  @POST("/api/auth/register")
  suspend fun register(@Body request: RegisterRequestDto): BaseResponse<RegisterResponse>

  @GET("/api/auth/profile")
  suspend fun getProfile(): UserProfileDataResponse

  companion object {
    operator fun invoke(retrofit: Retrofit): AuthService = retrofit.create()
  }
}
