package com.divinelink.core.data.network

import com.divinelink.core.model.preferences.ProxyConfig
import com.divinelink.core.network.network.NetworkService

interface NetworkRepository {
  suspend fun testConnection(config: ProxyConfig): Result<Unit>
}

class ProdNetworkRepository(
  private val service: NetworkService,
) : NetworkRepository {

  override suspend fun testConnection(config: ProxyConfig): Result<Unit> = service
    .checkConnection(config)
}
