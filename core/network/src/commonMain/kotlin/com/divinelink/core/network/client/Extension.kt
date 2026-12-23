package com.divinelink.core.network.client

import com.divinelink.core.commons.extensions.safeLet
import com.divinelink.core.datastore.PreferenceStorage
import com.divinelink.core.model.network.ProxyType
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.ProxyBuilder
import io.ktor.client.engine.http
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

inline fun <reified T> JsonElement.decode(): T = localJson.decodeFromJsonElement<T>(this)

fun HttpClientEngine.configureProxy(
  scope: CoroutineScope?,
  storage: PreferenceStorage?,
): HttpClientEngine = apply {
  scope?.launch {
    storage?.proxySettings?.collect { settings ->
      config.apply {
        when (settings.type) {
          ProxyType.NONE -> Unit
          ProxyType.SOCKS5 -> safeLet(settings.host, settings.port) { host, port ->
            proxy = ProxyBuilder.socks(
              host = host,
              port = port,
            )
          }

          ProxyType.HTTPS -> proxy = safeLet(settings.host, settings.port) { host, port ->
            ProxyBuilder.http("http://${host}:${port}")
          }
          null -> Unit
        }
      }
    }
  }
}
