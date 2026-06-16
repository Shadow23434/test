package com.ai.note.domain.usecase

import com.ai.note.domain.model.AppError
import com.ai.note.domain.model.EmployeeList
import com.ai.note.domain.repository.EmployeeRepository
import com.github.michaelbull.result.Result
import javax.inject.Inject

/*
 * Created by DucHH on 23/11/25
 */

class GetEmployeesUseCase @Inject constructor(
  private val employeeRepository: EmployeeRepository,
) {
  suspend operator fun invoke(): Result<EmployeeList, AppError> =
    employeeRepository.getEmployees()
}
