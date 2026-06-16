package com.ai.note.taker.voice.recorder.master.presentation.task

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ai.note.domain.model.Task
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue
import com.ai.note.taker.voice.recorder.master.presentation.theme.PrimaryBlue2

/*
 * Created by DucHH on 23/11/25
 */

@Composable
fun UpdateTaskDialog(
  task: Task,
  employees: List<com.ai.note.domain.model.Employee>,
  onDismiss: () -> Unit,
  onUpdate: (description: String?, priority: String?, assignee: String?) -> Unit,
  isUpdating: Boolean = false,
  modifier: Modifier = Modifier,
) {
  var description by remember(task) { mutableStateOf(task.description) }
  var priority by remember(task) { mutableStateOf(task.priority) }
  var assignee by remember(task) { mutableStateOf(task.assignee) }
  var isPriorityDropdownExpanded by remember { mutableStateOf(false) }
  var isAssigneeDropdownExpanded by remember { mutableStateOf(false) }

  // Helper to find employee name by ID
  val getEmployeeName = { id: String ->
    employees.find { it.id == id }?.name ?: id
  }

  Dialog(onDismissRequest = { if (!isUpdating) onDismiss() }) {
    Card(
      modifier = modifier
        .fillMaxWidth()
        .padding(16.dp),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(
        containerColor = Color.White,
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
      Column(
        modifier = Modifier
          .padding(24.dp)
          .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "Update Task",
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
          ),
          color = Color.Black,
          modifier = Modifier.align(Alignment.Start),
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Description") },
          placeholder = { Text("Enter task description") },
          modifier = Modifier.fillMaxWidth(),
          enabled = !isUpdating,
          maxLines = 3,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryBlue,
            focusedLabelColor = PrimaryBlue,
            cursorColor = PrimaryBlue,
          ),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Priority Dropdown
        CustomDropdownField(
          label = "Priority",
          value = priority.capitalize(),
          isExpanded = isPriorityDropdownExpanded,
          onExpandChange = { if (!isUpdating) isPriorityDropdownExpanded = it },
          enabled = !isUpdating
        )

        if (isPriorityDropdownExpanded) {
          CustomDropdownMenu(
            onDismiss = { isPriorityDropdownExpanded = false }
          ) {
            listOf("high", "medium", "low").forEach { priorityOption ->
              PriorityDropdownItem(
                priority = priorityOption,
                isSelected = priority == priorityOption,
                onClick = {
                  priority = priorityOption
                  isPriorityDropdownExpanded = false
                }
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Assignee Dropdown
        CustomDropdownField(
          label = "Assignee",
          value = getEmployeeName(assignee),
          isExpanded = isAssigneeDropdownExpanded,
          onExpandChange = { if (!isUpdating) isAssigneeDropdownExpanded = it },
          enabled = !isUpdating
        )

        if (isAssigneeDropdownExpanded) {
          CustomDropdownMenu(
            onDismiss = { isAssigneeDropdownExpanded = false }
          ) {
            if (employees.isEmpty()) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "No employees found",
                  color = Color.Gray,
                  style = MaterialTheme.typography.bodyMedium
                )
              }
            } else {
              LazyColumn(
                modifier = Modifier.height(300.dp)
              ) {
                items(employees) { employee ->
                  EmployeeDropdownItem(
                    employee = employee,
                    isSelected = assignee == employee.id,
                    onClick = {
                      assignee = employee.id
                      isAssigneeDropdownExpanded = false
                    }
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(
            onClick = onDismiss,
            enabled = !isUpdating,
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(
              text = "Cancel",
              style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
              ),
              color = Color.Gray,
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Button(
            onClick = {
              val updatedDesc = if (description != task.description) description else null
              val updatedPriority = if (priority != task.priority) priority else null
              val updatedAssignee = if (assignee != task.assignee) assignee else null
              onUpdate(updatedDesc, updatedPriority, updatedAssignee)
            },
            enabled = !isUpdating &&
              (description != task.description || priority != task.priority || assignee != task.assignee),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = PrimaryBlue,
              disabledContainerColor = PrimaryBlue.copy(alpha = 0.5f),
            ),
          ) {
            if (isUpdating) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = Color.White,
                strokeWidth = 2.dp,
              )
              Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
              text = "Update",
              style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
              ),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CustomDropdownField(
  label: String,
  value: String,
  isExpanded: Boolean,
  onExpandChange: (Boolean) -> Unit,
  enabled: Boolean,
  modifier: Modifier = Modifier
) {
  Box(modifier = modifier.fillMaxWidth()) {
    OutlinedTextField(
      value = value,
      onValueChange = {},
      label = { Text(label) },
      placeholder = { Text("Select $label") },
      modifier = Modifier
        .fillMaxWidth()
        .clickable(enabled = enabled) { onExpandChange(!isExpanded) },
      enabled = false,
      shape = RoundedCornerShape(12.dp),
      trailingIcon = {
        Icon(
          imageVector = Icons.Default.ArrowDropDown,
          contentDescription = "Dropdown",
          tint = if (enabled) PrimaryBlue else Color.Gray,
          modifier = Modifier.rotate(if (isExpanded) 180f else 0f)
        )
      },
      colors = OutlinedTextFieldDefaults.colors(
        disabledTextColor = Color.Black,
        disabledLabelColor = Color.Gray,
        disabledBorderColor = if (isExpanded) PrimaryBlue else Color.Gray,
        disabledTrailingIconColor = PrimaryBlue,
      ),
    )
  }
}

@Composable
private fun CustomDropdownMenu(
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  Spacer(modifier = Modifier.height(8.dp))
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
  ) {
    content()
  }
}

@Composable
private fun PriorityDropdownItem(
  priority: String,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
    color = if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else Color.Transparent
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        if (isSelected) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Selected",
            tint = PrimaryBlue,
            modifier = Modifier.size(20.dp)
          )
        } else {
          Spacer(modifier = Modifier.size(20.dp))
        }
        Text(
          text = priority.capitalize(),
          style = MaterialTheme.typography.bodyLarge.copy(
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
          ),
          color = if (isSelected) PrimaryBlue else Color.Black
        )
      }
      PriorityBadge(priority = priority)
    }
  }
}

@Composable
private fun EmployeeDropdownItem(
  employee: com.ai.note.domain.model.Employee,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  // Helper function to get platform display info
  val getPlatformInfo = {
    when {
      employee.uidPlatform.startsWith("clickup_", ignoreCase = true) -> "ClickUp"
      employee.platform == 1 -> "Telegram"
      else -> "Zalo"
    }
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
    color = if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else Color.Transparent
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      if (isSelected) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = "Selected",
          tint = PrimaryBlue,
          modifier = Modifier.size(20.dp)
        )
      } else {
        Spacer(modifier = Modifier.size(20.dp))
      }

      // Avatar placeholder
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(PrimaryBlue2.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = employee.name.take(1).uppercase(),
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue2
          )
        )
      }

      Column(
        modifier = Modifier.weight(1f)
      ) {
        Text(
          text = employee.name,
          style = MaterialTheme.typography.bodyLarge.copy(
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
          ),
          color = if (isSelected) PrimaryBlue else Color.Black
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text(
            text = getPlatformInfo(),
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
          )
        }
      }
    }
  }
}

private fun String.capitalize(): String {
  return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}
