package com.divinelink.core.model.preferences

import com.divinelink.core.model.network.ProxyType

data class ProxyConfig(
  val host: String?,
  val port: Int?,
  val username: String?,
  val password: String?,
  val type: ProxyType,
  val enabled: Boolean,
) {
  companion object {
    val initial = ProxyConfig(
      host = null,
      port = null,
      username = null,
      password = null,
      type = ProxyType.NONE,
      enabled = false,
    )
  }
}
