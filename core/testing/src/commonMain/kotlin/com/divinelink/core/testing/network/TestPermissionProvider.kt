package com.divinelink.core.testing.network

import com.divinelink.core.model.UIText
import com.divinelink.core.network.provider.PermissionProvider

class TestPermissionProvider(
  private val hasPermission: Boolean = true,
) : PermissionProvider {

  override val errorMessage: UIText
    get() = UIText.StringText("You need to provide access local network permission")

  override fun acquireLocalNetworkAccessPermission() {
    // Do nothing
  }

  override val hasLocalNetworkAccessPermission: Boolean
    get() = hasPermission
}
