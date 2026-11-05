package com.divinelink.core.data.network

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.divinelink.core.commons.util.isBuildVersionAtLeast
import com.divinelink.core.model.UIText
import com.divinelink.core.model.resources.Res
import com.divinelink.core.model.resources.needs_local_access_to_sync_with_seerr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class AndroidNetworkPermissionManager(
  private val context: Context,
) : NetworkPermissionManager {
  private val _isLocalNetworkAccessRequired = MutableStateFlow(value = false)
  override val isLocalNetworkAccessRequired: StateFlow<Boolean> = _isLocalNetworkAccessRequired

  override val errorMessage: UIText
    get() = UIText.ResourceText(Res.string.needs_local_access_to_sync_with_seerr)

  override val hasLocalNetworkAccessPermission: Boolean
    get() = if (isBuildVersionAtLeast(version = Build.VERSION_CODES.CINNAMON_BUN)) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_LOCAL_NETWORK,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }

  override fun acquireLocalNetworkAccessPermission() {
    _isLocalNetworkAccessRequired.value = true
  }

  override fun clearIsLocalNetworkAccessRequired() {
    _isLocalNetworkAccessRequired.value = false
  }
}
