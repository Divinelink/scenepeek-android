package com.divinelink.core.network.network

import com.divinelink.core.model.preferences.ProxyConfig
import com.divinelink.core.network.client.TMDbClient
import com.divinelink.core.network.client.setProxy
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get

interface NetworkService {
  suspend fun testConnection(): Result<Unit>
  suspend fun testProxyConfig(config: ProxyConfig): Result<Unit>
}

class ProdNetworkService(
  private val tmdbClient: TMDbClient,
) : NetworkService {
  private fun testKtorClient(config: ProxyConfig) = HttpClient {
    install(HttpTimeout) {
      requestTimeoutMillis = TIMEOUT_MILLIS
      connectTimeoutMillis = TIMEOUT_MILLIS
      socketTimeoutMillis = TIMEOUT_MILLIS
    }

    engine {
      proxy = config.setProxy()
    }
  }

  override suspend fun testProxyConfig(
    config: ProxyConfig,
  ): Result<Unit> = runCatching {
    testKtorClient(config).get(urlString = TEST_URL)
  }

  override suspend fun testConnection(): Result<Unit> = runCatching {
    tmdbClient.client.get(urlString = TEST_URL)
  }

  companion object {
    private const val TEST_URL = "https://clients3.google.com/generate_204"
    private const val TIMEOUT_MILLIS = 10_000L
  }
}
