package com.divinelink.core.data.network

import com.divinelink.core.network.provider.PermissionProvider
import kotlinx.coroutines.flow.StateFlow

interface NetworkPermissionManager : PermissionProvider {
  val isLocalNetworkAccessRequired: StateFlow<Boolean>
  fun clearIsLocalNetworkAccessRequired()
}
