package com.divinelink.core.model.network

enum class ProxyType(val value: String) {
  NONE("none"),
  SOCKS5("socks5"),
  ;

  companion object {
    fun from(value: String?): ProxyType = ProxyType.entries.find { it.value == value } ?: NONE
  }
}
