package com.divinelink.core.ui.manager

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.NSObject
import kotlin.coroutines.resume

@Composable
actual fun rememberPermissionsManager(): PermissionsManager = remember { IosPermissionsManager() }

private class IosPermissionsManager : PermissionsManager {

  private val locationManager = CLLocationManager()
  private val locationDelegate = LocationAuthDelegate()
  private var notificationsGranted = false

  init {
    locationManager.delegate = locationDelegate
    refreshNotificationStatus()
  }

  @Composable
  override fun getPermissionsLauncher(
    onResult: (Map<Permission, Boolean>) -> Unit,
  ): PermissionsLauncher {
    val currentOnResult by rememberUpdatedState(onResult)
    val scope = rememberCoroutineScope()
    return remember(scope) {
      PermissionsLauncher { permissions ->
        scope.launch {
          val results = LinkedHashMap<Permission, Boolean>()
          for (permission in permissions) {
            results[permission] = request(permission)
          }
          currentOnResult(results)
        }
      }
    }
  }

  override fun checkPermission(permission: Permission): Boolean = when (permission) {
    Permission.Notifications -> notificationsGranted
    Permission.LocalNetwork -> true
  }

  override fun shouldShowRequestPermissionRationale(permission: Permission): Boolean = false

  override fun openAppSettings() {
    val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
    UIApplication.sharedApplication.openURL(
      url,
      options = emptyMap<Any?, Any>(),
      completionHandler = null,
    )
  }

  private suspend fun request(permission: Permission): Boolean = when (permission) {
    Permission.Notifications -> requestNotifications()
    Permission.LocalNetwork -> true
  }

  private suspend fun requestNotifications(): Boolean =
    suspendCancellableCoroutine { cont ->
      val options = UNAuthorizationOptionAlert or
        UNAuthorizationOptionBadge or
        UNAuthorizationOptionSound

      UNUserNotificationCenter.currentNotificationCenter()
        .requestAuthorizationWithOptions(options) { granted, _ ->
          notificationsGranted = granted
          cont.resume(granted)
        }
    }

  private fun refreshNotificationStatus() {
    UNUserNotificationCenter.currentNotificationCenter()
      .getNotificationSettingsWithCompletionHandler { settings ->
        val status = settings?.authorizationStatus
        notificationsGranted = status == UNAuthorizationStatusAuthorized ||
          status == UNAuthorizationStatusProvisional
      }
  }
}

private class LocationAuthDelegate : NSObject(), CLLocationManagerDelegateProtocol {
  var onChange: (() -> Unit)? = null

  override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
    onChange?.invoke()
  }
}
