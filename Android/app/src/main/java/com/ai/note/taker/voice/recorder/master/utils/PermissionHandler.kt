package com.ai.note.taker.voice.recorder.master.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/*
 * Created by DucHH on 19/11/25
 */

@Composable
fun RequestAudioPermissions(
  onPermissionsGranted: () -> Unit,
  onPermissionsDenied: () -> Unit,
) {
  val context = LocalContext.current
  var permissionsGranted by remember { mutableStateOf(false) }
  
  val permissions = buildList {
    add(Manifest.permission.RECORD_AUDIO)
    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
      add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
      add(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
  }
  
  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions(),
  ) { permissionsMap ->
    permissionsGranted = permissionsMap.values.all { it }
    if (permissionsGranted) {
      onPermissionsGranted()
    } else {
      onPermissionsDenied()
    }
  }
  
  LaunchedEffect(Unit) {
    val allPermissionsGranted = permissions.all { permission ->
      ContextCompat.checkSelfPermission(
        context,
        permission,
      ) == PackageManager.PERMISSION_GRANTED
    }
    
    if (allPermissionsGranted) {
      onPermissionsGranted()
    } else {
      permissionLauncher.launch(permissions.toTypedArray())
    }
  }
}

fun hasAudioPermissions(context: Context): Boolean {
  val permissions = buildList {
    add(Manifest.permission.RECORD_AUDIO)
    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
      add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
      add(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
  }
  
  return permissions.all { permission ->
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
  }
}

