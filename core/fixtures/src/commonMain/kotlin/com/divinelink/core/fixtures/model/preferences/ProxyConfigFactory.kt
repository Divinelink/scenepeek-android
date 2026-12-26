package com.divinelink.core.fixtures.model.preferences

import com.divinelink.core.model.network.ProxyType
import com.divinelink.core.model.preferences.ProxyConfig

object ProxyConfigFactory {

  val initial = ProxyConfig.initial

  val socks = ProxyConfig(
    host = "192.168.2.1",
    port = 1080,
    username = null,
    password = null,
    type = ProxyType.SOCKS5,
  )

  val https = ProxyConfig(
    host = "192.168.2.1",
    port = 9080,
    username = null,
    password = null,
    type = ProxyType.HTTPS,
  )
}
