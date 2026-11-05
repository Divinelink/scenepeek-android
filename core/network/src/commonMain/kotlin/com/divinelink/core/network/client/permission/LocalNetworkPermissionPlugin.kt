package com.divinelink.core.network.client.permission

import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.createClientPlugin

val LocalNetworkPermissionPlugin = createClientPlugin("LocalNetworkPermission") {
  on(Send) { request ->
    val provider = request.attributes.getOrNull(PermissionProviderKey) ?: return@on proceed(request)

    if (request.url.build().isLocalAddress()) {

      if (!provider.hasLocalNetworkAccessPermission) {
        provider.acquireLocalNetworkAccessPermission()

        if (!provider.hasLocalNetworkAccessPermission) {
          throw LocalNetworkAccessException(
            "Nearby Devices permission required for local network access.",
          )
        }
      }
    }

    proceed(request)
  }
}
