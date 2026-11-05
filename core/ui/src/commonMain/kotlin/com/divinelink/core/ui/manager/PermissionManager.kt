package com.divinelink.core.ui.manager

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember

enum class Permission {
  Notifications,

  /**
   * Access to devices on the local network (LAN).
   * Android: `ACCESS_LOCAL_NETWORK` runtime permission (Android 17+, and only enforced for apps
   * targeting SDK 37+; otherwise treated as granted).
   * iOS: there is no API to request or check it. The system prompts automatically the first time
   * the app touches the LAN, so this is always reported as granted.
   */
  LocalNetwork,
}

fun interface PermissionLauncher {
  fun launch(permission: Permission)
}

fun interface PermissionsLauncher {
  fun launch(permissions: List<Permission>)
}

@Immutable
interface PermissionsManager {

  @Composable
  fun getLauncher(onResult: (Boolean) -> Unit): PermissionLauncher {
    val launcher = getPermissionsLauncher { results -> onResult(results.values.all { it }) }
    return remember(launcher) {
      PermissionLauncher { permission -> launcher.launch(listOf(permission)) }
    }
  }

  @Composable
  fun getPermissionsLauncher(
    onResult: (Map<Permission, Boolean>) -> Unit,
  ): PermissionsLauncher

  fun checkPermission(permission: Permission): Boolean

  fun checkPermissions(permissions: List<Permission>): Boolean = permissions
    .all { checkPermission(it) }

  fun shouldShowRequestPermissionRationale(permission: Permission): Boolean

  fun openAppSettings()
}

@Composable
expect fun rememberPermissionsManager(): PermissionsManager
