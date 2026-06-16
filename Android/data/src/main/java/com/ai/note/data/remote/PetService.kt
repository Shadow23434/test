package com.ai.note.data.remote

import com.ai.note.data.remote.response.CatResponse
import retrofit2.Retrofit
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Query

interface PetService {

  @GET("breeds?attach_breed=0")
  suspend fun getListPets(@Query("page") page: Int, @Query("limit") limit: Int): List<CatResponse>

  companion object {
    operator fun invoke(retrofit: Retrofit): PetService = retrofit.create()
  }
}
