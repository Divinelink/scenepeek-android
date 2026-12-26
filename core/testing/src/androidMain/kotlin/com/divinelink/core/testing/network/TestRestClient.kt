package com.divinelink.core.testing.network

import JvmUnitTestDemoAssetManager
import com.divinelink.core.fixtures.core.commons.PreviewBuildConfigProvider
import com.divinelink.core.network.client.TMDbClient
import com.divinelink.core.testing.commons.provider.TestSecretProvider
import com.divinelink.core.testing.storage.FakePreferenceStorage
import com.divinelink.core.testing.testScope

class TestRestClient {

  lateinit var restClient: TMDbClient

  /**
   * Mocks the response of a GET request
   * @param jsonFileName The name of the JSON file to be used as the response
   * eg. "person-details.json"
   */
  suspend inline fun <reified T : Any> mockGetResponse(
    url: String,
    jsonFileName: String,
  ) {
    val json = JvmUnitTestDemoAssetManager.open(jsonFileName).use {
      it.readBytes().decodeToString().trimIndent()
    }

    restClient = TMDbClient(
      engine = mockEngine(json),
      config = PreviewBuildConfigProvider(),
      secret = TestSecretProvider(),
      storage = FakePreferenceStorage(),
      scope = testScope,
    )

    restClient.get<T>(url = url)
  }

  suspend inline fun <reified T : Any> mockGet(
    url: String,
    json: String,
  ) {
    restClient = TMDbClient(
      engine = mockEngine(json),
      config = PreviewBuildConfigProvider(),
      secret = TestSecretProvider(),
      storage = FakePreferenceStorage(),
      scope = testScope,
    )

    restClient.get<T>(url = url)
  }

  suspend inline fun <reified T : Any> mockDelete(
    url: String,
    response: String,
  ) {
    restClient = TMDbClient(
      engine = mockEngine(response),
      config = PreviewBuildConfigProvider(),
      secret = TestSecretProvider(),
      storage = FakePreferenceStorage(),
      scope = testScope,
    )

    restClient.delete<T>(url = url)
  }

  suspend inline fun <reified T : Any, reified V : Any> mockPost(
    url: String,
    body: T,
    response: String,
  ) {
    restClient = TMDbClient(
      engine = mockEngine(response),
      config = PreviewBuildConfigProvider(),
      secret = TestSecretProvider(),
      storage = FakePreferenceStorage(),
      scope = testScope,
    )

    return restClient.post(url = url, body = body)
  }
}
