package com.ai.note.data.repository

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.data.datasource.local.EmployeeLocalDataSource
import com.ai.note.data.datasource.remote.EmployeeRemoteDataSource
import com.ai.note.data.mapper.toEmployeeDomain
import com.ai.note.data.mapper.toEmployeeListDomain
import com.ai.note.data.mapper.toEmployeeProtoEntity
import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Employee
import com.ai.note.domain.model.EmployeeList
import com.ai.note.domain.repository.EmployeeRepository
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
 * Created by DucHH on 23/11/25
 */

internal class EmployeeRepositoryImpl @Inject constructor(
  private val appCoroutineDispatchers: AppCoroutineDispatchers,
  private val employeeRemoteDataSource: EmployeeRemoteDataSource,
  private val employeeLocalDataSource: EmployeeLocalDataSource,
) : EmployeeRepository {

  override suspend fun getEmployees(): Result<EmployeeList, AppError> =
    withContext(appCoroutineDispatchers.io) {
      employeeRemoteDataSource.getEmployees()
        .map { response ->
          val employeeList = response.toEmployeeListDomain()
          // Save to local DataStore
          val protoEntities = employeeList.employees.map { it.toEmployeeProtoEntity() }
          employeeLocalDataSource.saveEmployees(protoEntities)
          employeeList
        }
    }

  override fun getLocalEmployees(): Flow<List<Employee>> =
    employeeLocalDataSource.getAllEmployees()
      .map { entities -> entities.map { it.toEmployeeDomain() } }

  override suspend fun syncEmployees(): Result<Unit, AppError> =
    withContext(appCoroutineDispatchers.io) {
      employeeRemoteDataSource.getEmployees()
        .map { response ->
          val protoEntities = response.data.map { 
            it.toEmployeeDomain().toEmployeeProtoEntity() 
          }
          employeeLocalDataSource.clearEmployees()
          employeeLocalDataSource.saveEmployees(protoEntities)
        }
    }
}
