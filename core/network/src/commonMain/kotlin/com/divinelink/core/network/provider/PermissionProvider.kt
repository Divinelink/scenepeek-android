package com.divinelink.core.network.provider

import com.divinelink.core.model.UIText

interface PermissionProvider {
  val errorMessage: UIText
  val hasLocalNetworkAccessPermission: Boolean
  fun acquireLocalNetworkAccessPermission()
}
