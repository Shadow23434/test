package com.ai.note.taker.voice.recorder.master.presentation.taskdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.note.domain.model.Employee
import com.ai.note.domain.repository.EmployeeRepository
import com.github.michaelbull.result.fold
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/*
 * Created by DucHH on 24/11/25
 */

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
  private val employeeRepository: EmployeeRepository,
) : ViewModel() {

  private val _employees = MutableStateFlow<List<Employee>>(emptyList())
  val employees: StateFlow<List<Employee>> = _employees.asStateFlow()

  init {
    loadEmployees()
  }

  private fun loadEmployees() {
    viewModelScope.launch {
      // Try to get from local first
      employeeRepository.getLocalEmployees().collect { localEmployees ->
        if (localEmployees.isNotEmpty()) {
          _employees.value = localEmployees
          Timber.tag("TaskDetailVM").d("Loaded ${localEmployees.size} employees from local")
        } else {
          // If local is empty, fetch from server
          fetchEmployeesFromServer()
        }
      }
    }
  }

  private fun fetchEmployeesFromServer() {
    viewModelScope.launch {
      employeeRepository.getEmployees().fold(
        success = { employeeList ->
          _employees.value = employeeList.employees
          Timber.tag("TaskDetailVM").d("Fetched ${employeeList.employees.size} employees from server")
        },
        failure = { error ->
          Timber.tag("TaskDetailVM").e(error, "Failed to fetch employees")
        }
      )
    }
  }
}

