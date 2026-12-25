package com.divinelink.core.model.network

import com.divinelink.core.model.resources.Res
import com.divinelink.core.model.resources.none
import com.divinelink.core.model.resources.proxy_http
import com.divinelink.core.model.resources.proxy_https
import com.divinelink.core.model.resources.proxy_socks5
import org.jetbrains.compose.resources.StringResource

enum class ProxyType(val value: String, val resource: StringResource) {
  NONE("none", Res.string.none),
  HTTP("HTTP", Res.string.proxy_http),
  HTTPS("HTTPS", Res.string.proxy_https),
  SOCKS5("socks5", Res.string.proxy_socks5),
  ;

  companion object {
    fun from(value: String?): ProxyType = ProxyType.entries.find { it.value == value } ?: NONE
  }
}
