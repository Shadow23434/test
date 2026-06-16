package com.ai.note.data.remote

import com.ai.note.data.remote.response.EmployeeListResponse
import retrofit2.Retrofit
import retrofit2.create
import retrofit2.http.GET

/*
 * Created by DucHH on 23/11/25
 */
interface EmployeeService {
  @GET("/api/employees")
  suspend fun getEmployees(): EmployeeListResponse

  companion object {
    operator fun invoke(retrofit: Retrofit): EmployeeService = retrofit.create()
  }
}
