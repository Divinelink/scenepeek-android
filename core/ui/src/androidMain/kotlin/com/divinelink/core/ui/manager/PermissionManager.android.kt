package com.divinelink.core.ui.manager

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.divinelink.core.commons.util.isBuildVersionAtLeast

@Composable
actual fun rememberPermissionsManager(): PermissionsManager {
  val context = LocalContext.current
  return remember(context) { AndroidPermissionsManager(context) }
}

private class AndroidPermissionsManager(private val context: Context) : PermissionsManager {

  @Composable
  override fun getPermissionsLauncher(
    onResult: (Map<Permission, Boolean>) -> Unit,
  ): PermissionsLauncher {
    val currentOnResult by rememberUpdatedState(onResult)
    var requested by remember { mutableStateOf(emptyList<Permission>()) }

    val launcher = rememberLauncherForActivityResult(
      ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
      currentOnResult(
        requested.associateWith { permission ->
          permission.toAndroid().all { result[it] == true }
        },
      )
    }

    return remember(launcher) {
      PermissionsLauncher { permissions ->
        requested = permissions
        val strings = permissions.flatMap { it.toAndroid() }.distinct()
        if (strings.isEmpty()) {
          currentOnResult(permissions.associateWith { true })
        } else {
          launcher.launch(strings.toTypedArray())
        }
      }
    }
  }

  override fun checkPermission(permission: Permission): Boolean =
    permission.toAndroid().all {
      ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

  override fun shouldShowRequestPermissionRationale(permission: Permission): Boolean {
    val activity = context.findActivity() ?: return false
    return permission.toAndroid().any {
      ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
    }
  }

  override fun openAppSettings() {
    val intent = Intent(
      Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
      Uri.fromParts("package", context.packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    context.startActivity(intent)
  }
}

private fun Permission.toAndroid(): List<String> = when (this) {
  Permission.Notifications -> if (isBuildVersionAtLeast(Build.VERSION_CODES.TIRAMISU)) {
    listOf(Manifest.permission.POST_NOTIFICATIONS)
  } else {
    emptyList()
  }
  Permission.LocalNetwork -> if (isBuildVersionAtLeast(Build.VERSION_CODES.CINNAMON_BUN)) {
    listOf(Manifest.permission.ACCESS_LOCAL_NETWORK)
  } else {
    emptyList()
  }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}
