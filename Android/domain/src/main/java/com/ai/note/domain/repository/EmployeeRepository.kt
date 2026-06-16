package com.ai.note.domain.repository

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.Employee
import com.ai.note.domain.model.EmployeeList
import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow

/*
 * Created by DucHH on 23/11/25
 */
interface EmployeeRepository {
  suspend fun getEmployees(): Result<EmployeeList, AppError>
  fun getLocalEmployees(): Flow<List<Employee>>
  suspend fun syncEmployees(): Result<Unit, AppError>
}
