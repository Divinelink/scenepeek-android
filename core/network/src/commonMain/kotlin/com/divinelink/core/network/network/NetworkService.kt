package com.divinelink.core.network.network

import com.divinelink.core.datastore.PreferenceStorage
import com.divinelink.core.model.preferences.ProxyConfig
import com.divinelink.core.network.client.setProxy
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import kotlinx.coroutines.CoroutineScope

interface NetworkService {
  suspend fun checkConnection(config: ProxyConfig): Result<Unit>
}

class ProdNetworkService(
  val scope: CoroutineScope,
  val storage: PreferenceStorage,
) : NetworkService {
  private fun testKtorClient(config: ProxyConfig) = HttpClient {
    engine {
      proxy = config.setProxy()
    }
  }

  override suspend fun checkConnection(
    config: ProxyConfig,
  ): Result<Unit> = runCatching {
    testKtorClient(config).get(urlString = "https://clients3.google.com/generate_204")
  }
}
