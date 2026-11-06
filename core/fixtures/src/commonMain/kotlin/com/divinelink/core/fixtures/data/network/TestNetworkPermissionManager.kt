package com.divinelink.core.fixtures.data.network

import com.divinelink.core.data.network.NetworkPermissionManager
import com.divinelink.core.model.UIText
import com.divinelink.core.model.resources.Res
import com.divinelink.core.model.resources.needs_local_access_to_sync_with_seerr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TestNetworkPermissionManager(
  private val hasPermission: Boolean = true,
) : NetworkPermissionManager {
  private val _isLocalNetworkAccessRequired = MutableStateFlow(value = false)
  override val isLocalNetworkAccessRequired: StateFlow<Boolean> = _isLocalNetworkAccessRequired

  override val errorMessage: UIText
    get() = UIText.ResourceText(Res.string.needs_local_access_to_sync_with_seerr)

  override val hasLocalNetworkAccessPermission: Boolean
    get() = hasPermission

  override fun acquireLocalNetworkAccessPermission() {
    _isLocalNetworkAccessRequired.value = true
  }

  override fun clearIsLocalNetworkAccessRequired() {
    _isLocalNetworkAccessRequired.value = false
  }
}
