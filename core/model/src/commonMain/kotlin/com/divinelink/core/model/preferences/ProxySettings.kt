package com.divinelink.core.model.preferences

import com.divinelink.core.model.network.ProxyType

data class ProxySettings(
  val host: String?,
  val port: Int?,
  val username: String?,
  val password: String?,
  val type: ProxyType?,
) {
  companion object {
    val initial = ProxySettings(
      host = null,
      port = null,
      username = null,
      password = null,
      type = null,
    )
  }
}
