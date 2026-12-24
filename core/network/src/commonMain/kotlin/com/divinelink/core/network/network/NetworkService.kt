package com.divinelink.core.network.network

import com.divinelink.core.commons.provider.BuildConfigProvider
import com.divinelink.core.datastore.PreferenceStorage
import com.divinelink.core.model.preferences.ProxyConfig
import com.divinelink.core.network.client.ktorClient
import com.divinelink.core.network.client.setProxy
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.request.get
import kotlinx.coroutines.CoroutineScope

interface NetworkService {
  suspend fun testConnection(): Result<Unit>
  suspend fun testProxyConfig(config: ProxyConfig): Result<Unit>
}

class ProdNetworkService(
  private val config: BuildConfigProvider,
  private val engine: HttpClientEngine,
  private val storage: PreferenceStorage,
  private val scope: CoroutineScope,
) : NetworkService {
  private fun testKtorClient(config: ProxyConfig) = HttpClient {
    engine {
      proxy = config.setProxy()
    }
  }

  private val prodClient = ktorClient(
    engine = engine,
    config = config,
    scope = scope,
    storage = storage,
  )

  override suspend fun testProxyConfig(
    config: ProxyConfig,
  ): Result<Unit> = runCatching {
    testKtorClient(config).get(urlString = TEST_URL)
  }

  override suspend fun testConnection(): Result<Unit> = runCatching {
    prodClient.get(urlString = TEST_URL)
  }

  companion object {
    private const val TEST_URL = "https://clients3.google.com/generate_204"
  }
}
