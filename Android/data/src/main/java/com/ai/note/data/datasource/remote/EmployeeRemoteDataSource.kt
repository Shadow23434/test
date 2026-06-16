package com.ai.note.data.datasource.remote

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.mapper.either.RemoteErrorMapper
import com.ai.note.data.mapper.either.catchingApiException
import com.ai.note.data.remote.EmployeeService
import com.ai.note.data.remote.response.EmployeeListResponse
import com.ai.note.domain.model.AppError.ApiException
import com.github.michaelbull.result.Result
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
 * Created by DucHH on 23/11/25
 */

interface EmployeeRemoteDataSource {
  suspend fun getEmployees(): Result<EmployeeListResponse, ApiException>
}

internal class EmployeeRemoteDataSourceImpl @Inject constructor(
  private val remoteErrorMapper: RemoteErrorMapper,
  private val coroutineDispatchers: AppCoroutineDispatchers,
  private val employeeService: EmployeeService,
) : EmployeeRemoteDataSource {

  override suspend fun getEmployees(): Result<EmployeeListResponse, ApiException> =
    withContext(coroutineDispatchers.io) {
      catchingApiException(remoteErrorMapper) {
        employeeService.getEmployees()
      }
    }
}
