package com.divinelink.core.testing.network

import com.divinelink.core.datastore.auth.SavedState
import com.divinelink.core.datastore.auth.SavedStateStorage
import com.divinelink.core.fixtures.core.commons.PreviewBuildConfigProvider
import com.divinelink.core.network.client.SeerrClient
import com.divinelink.core.network.client.get
import com.divinelink.core.network.client.post
import com.divinelink.core.testing.storage.TestSavedStateStorage

class TestSeerrClient {

  lateinit var client: SeerrClient
  var storage: SavedStateStorage = TestSavedStateStorage()

  suspend fun withAccount(account: SavedState.JellyseerrCredentials) = apply {
    storage.setJellyseerrCredentials(account)
  }

  suspend inline fun <reified T : Any> mockGetResponse(
    url: String,
    json: String,
  ) {
    client = SeerrClient(
      engine = mockEngine(json),
      savedStateStorage = storage,
      config = PreviewBuildConfigProvider(),
      permissionProvider = TestPermissionProvider(),
    )

    client.client.get<T>(url = url)
  }

  suspend inline fun <reified T : Any> mockPostResponse(
    url: String,
    json: String,
  ) {
    client = SeerrClient(
      engine = mockEngine(json),
      savedStateStorage = storage,
      config = PreviewBuildConfigProvider(),
      permissionProvider = TestPermissionProvider(),
    )

    client.client.post<Unit, T>(url = url, body = Unit)
  }
}
