package com.ai.note.data.mapper

import com.ai.note.data.LocalPreferences
import com.ai.note.data.remote.response.EmployeeListResponse
import com.ai.note.data.remote.response.EmployeeResponse
import com.ai.note.domain.model.Employee
import com.ai.note.domain.model.EmployeeList

/*
 * Created by DucHH on 23/11/25
 */

fun EmployeeResponse.toEmployeeDomain() = Employee(
  id = id,
  name = name,
  dateOfBirth = dateOfBirth,
  platform = platform,
  uidPlatform = uidPlatform,
  userId = userId,
  createdAt = createdAt,
  updatedAt = updatedAt,
)

fun EmployeeListResponse.toEmployeeListDomain() = EmployeeList(
  employees = data.map { it.toEmployeeDomain() },
)

fun Employee.toEmployeeProtoEntity() = LocalPreferences.EmployeeEntity.newBuilder()
  .setId(id)
  .setName(name)
  .setDateOfBirth(dateOfBirth ?: "")
  .setPlatform(platform)
  .setUidPlatform(uidPlatform)
  .setUserId(userId)
  .setCreatedAt(createdAt)
  .setUpdatedAt(updatedAt)
  .build()

fun LocalPreferences.EmployeeEntity.toEmployeeDomain() = Employee(
  id = id,
  name = name,
  dateOfBirth = dateOfBirth.takeIf { it.isNotEmpty() },
  platform = platform,
  uidPlatform = uidPlatform,
  userId = userId,
  createdAt = createdAt,
  updatedAt = updatedAt,
)
