package com.divinelink.core.data.network

import com.divinelink.core.model.preferences.ProxyConfig
import com.divinelink.core.network.network.NetworkService

interface NetworkRepository {
  suspend fun testProxyConfig(config: ProxyConfig): Result<Unit>
  suspend fun testConnection(): Result<Unit>
}

class ProdNetworkRepository(
  private val service: NetworkService,
) : NetworkRepository {

  override suspend fun testProxyConfig(config: ProxyConfig): Result<Unit> = service
    .testProxyConfig(config)

  override suspend fun testConnection(): Result<Unit> = service.testConnection()
}
