package com.divinelink.core.network.client.permission

import io.ktor.http.Url

@Suppress("ReturnCount")
fun Url.isLocalAddress(): Boolean {
  val host = this.host.lowercase()

  if (host == "localhost" || host == "127.0.0.1" || host == "::1") {
    return true
  }

  if (host.endsWith(".local") || host.endsWith(".home")) {
    return true
  }

  if (host.startsWith("10.")) return true

  if (host.startsWith("172.")) {
    val parts = host.split(".")
    if (parts.size >= 2) {
      val secondOctet = parts[1].toIntOrNull()
      if (secondOctet != null && secondOctet in 16..31) {
        return true
      }
    }
  }

  if (host.startsWith("192.168.")) return true

  if (host.startsWith("169.254.")) return true

  return false
}
