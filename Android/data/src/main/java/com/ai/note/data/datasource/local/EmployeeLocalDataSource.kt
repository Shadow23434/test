package com.ai.note.data.datasource.local

import androidx.datastore.core.DataStore
import com.ai.note.core.dispatcher.AppCoroutineScope
import com.ai.note.data.LocalPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

/*
 * Created by DucHH on 23/11/25
 */

interface EmployeeLocalDataSource {
  fun getAllEmployees(): Flow<List<LocalPreferences.EmployeeEntity>>
  suspend fun saveEmployees(employees: List<LocalPreferences.EmployeeEntity>)
  suspend fun clearEmployees()
}

internal class EmployeeLocalDataSourceImpl @Inject constructor(
  private val dataStore: DataStore<LocalPreferences>,
  private val appCoroutineScope: AppCoroutineScope,
) : EmployeeLocalDataSource {

  override fun getAllEmployees(): Flow<List<LocalPreferences.EmployeeEntity>> =
    dataStore.data.map { it.employeesList }

  override suspend fun saveEmployees(employees: List<LocalPreferences.EmployeeEntity>) {
    appCoroutineScope.launch {
      dataStore.updateData { preferences ->
        preferences.toBuilder()
          .clearEmployees()
          .addAllEmployees(employees)
          .build()
      }
    }.join()
  }

  override suspend fun clearEmployees() {
    appCoroutineScope.launch {
      dataStore.updateData { preferences ->
        preferences.toBuilder()
          .clearEmployees()
          .build()
      }
    }.join()
  }
}
