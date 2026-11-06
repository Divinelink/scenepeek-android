package com.divinelink.core.network.client.permission

import com.divinelink.core.model.exception.AppException
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.createClientPlugin

val LocalNetworkPermissionPlugin = createClientPlugin("LocalNetworkPermission") {
  on(Send) { request ->
    val provider = request.attributes.getOrNull(PermissionProviderKey) ?: return@on proceed(request)

    if (request.url.build().isLocalAddress()) {

      if (!provider.hasLocalNetworkAccessPermission) {
        provider.acquireLocalNetworkAccessPermission()

        if (!provider.hasLocalNetworkAccessPermission) {
          throw AppException.MissingLocalNetworkAccess(
            "Your request was interrupted because the app needs local network access." +
              " You can enable this in your device settings.",
          )
        }
      }
    }

    proceed(request)
  }
}
