package com.ai.note.data.remote.response

import com.ai.note.data.remote.request.RefreshTokenRequestDto
import retrofit2.Retrofit
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.POST

/*
 * Created by DucHH on 17/11/25
 */
interface RefreshTokenService {
  @POST("/api/auth/refresh")
  suspend fun refreshToken(@Body request: RefreshTokenRequestDto): BaseResponse<RefreshTokenResponse>

  companion object {
    operator fun invoke(retrofit: Retrofit): RefreshTokenService = retrofit.create()
  }
}
