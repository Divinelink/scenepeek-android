package com.divinelink.core.network.client

import JvmUnitTestDemoAssetManager
import com.divinelink.core.commons.provider.BuildConfigProvider
import com.divinelink.core.commons.util.encodeToString
import com.divinelink.core.fixtures.core.commons.PreviewBuildConfigProvider
import com.divinelink.core.fixtures.core.network.jellyseerr.model.JellyseerrRequestMediaResponseFactory
import com.divinelink.core.model.exception.AppException
import com.divinelink.core.network.jellyseerr.model.JellyseerrRequestMediaBodyApi
import com.divinelink.core.network.jellyseerr.model.JellyseerrRequestMediaResponse
import com.divinelink.core.testing.factories.api.jellyseerr.JellyseerrRequestMediaBodyApiFactory
import com.divinelink.core.testing.factories.datastore.auth.JellyseerrAccountFactory
import com.divinelink.core.testing.network.TestPermissionProvider
import com.divinelink.core.testing.storage.TestSavedStateStorage
import com.google.common.truth.Truth.assertThat
import io.kotest.matchers.shouldBe
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith

class SeerrRestClientTest {

  private lateinit var client: SeerrClient
  private lateinit var engine: HttpClientEngine
  private lateinit var config: BuildConfigProvider

  @BeforeTest
  fun setup() {
    config = PreviewBuildConfigProvider()
  }

  @Test
  fun `test unauthorized request triggers reAuthentication`() = runTest {
    JvmUnitTestDemoAssetManager.open("request-movie.json").use {
      val requestResponse = it.readBytes().decodeToString().trimIndent()

      val requestHistory = mutableListOf<Pair<String, HttpStatusCode>>()

      val expectedRequests = listOf(
        "http://localhost:5055/api/v1/request" to HttpStatusCode.Unauthorized,
        "http://localhost:5055/api/v1/auth/local" to HttpStatusCode.OK,
        "http://localhost:5055/api/v1/request" to HttpStatusCode.OK,
      )

      var requestCount = 0

      engine = MockEngine { request ->
        when (request.method) {
          HttpMethod.Get -> respond(
            content = "Failed to authenticate",
            status = HttpStatusCode.Unauthorized,
          )
          HttpMethod.Post -> {
            val response = if (requestCount == 0) {
              respond(
                content = "Failed to authenticate",
                status = HttpStatusCode.Unauthorized,
              )
            } else {
              respond(
                content = requestResponse,
                status = HttpStatusCode.OK,
              )
            }
            requestCount++
            response.also { requestHistory.add(request.url.toString() to response.statusCode) }
          }
          else -> error("Unexpected request method: ${request.method}")
        }
      }

      client = SeerrClient(
        engine = engine,
        config = config,
        permissionProvider = TestPermissionProvider(),
        savedStateStorage = TestSavedStateStorage().apply {
          setJellyseerrCredentials(JellyseerrAccountFactory.zabaob())
        },
      )

      // Initial request
      client.post<JellyseerrRequestMediaBodyApi, JellyseerrRequestMediaResponse>(
        url = "http://localhost:5055/api/v1/request",
        body = JellyseerrRequestMediaBodyApiFactory.movie(),
      )

      assertThat(requestHistory.size).isEqualTo(3)
      assertThat(requestHistory).isEqualTo(expectedRequests)
    }
  }

  @Test
  fun `test reAuthentication with invalidCredentials throws UnauthorizedException`() = runTest {
    val requestHistory = mutableListOf<Pair<String, HttpStatusCode>>()

    val expectedRequests = listOf(
      "http://localhost:5055/api/v1/request" to HttpStatusCode.Unauthorized,
      "http://localhost:5055/api/v1/auth/local" to HttpStatusCode.Unauthorized,
      "http://localhost:5055/api/v1/request" to HttpStatusCode.Unauthorized,
      "http://localhost:5055/api/v1/auth/local" to HttpStatusCode.Unauthorized,
    )

    engine = MockEngine { request ->
      when (request.method) {
        HttpMethod.Get -> respond(
          content = "Failed to authenticate",
          status = HttpStatusCode.Unauthorized,
        )
        HttpMethod.Post -> {
          respond(
            content = "Failed to authenticate",
            status = HttpStatusCode.Unauthorized,
          ).also {
            requestHistory.add(request.url.toString() to it.statusCode)
          }
        }
        else -> error("Unexpected request method: ${request.method}")
      }
    }

    client = SeerrClient(
      engine = engine,
      config = config,
      permissionProvider = TestPermissionProvider(),
      savedStateStorage = TestSavedStateStorage().apply {
        setJellyseerrCredentials(JellyseerrAccountFactory.zabaob())
      },
    )

    assertFailsWith<AppException.Unauthorized> {
      client.post<JellyseerrRequestMediaBodyApi, JellyseerrRequestMediaResponse>(
        url = "http://localhost:5055/api/v1/request",
        body = JellyseerrRequestMediaBodyApiFactory.movie(),
      )
    }

    assertThat(requestHistory.size).isEqualTo(4)
    assertThat(requestHistory).isEqualTo(expectedRequests)
  }

  @Test
  fun `test reAuthentication without password throws InvalidCredentials`() = runTest {
    engine = MockEngine {
      respond(
        content = "Failed to authenticate",
        status = HttpStatusCode.Unauthorized,
      )
    }

    client = SeerrClient(
      engine = engine,
      config = config,
      permissionProvider = TestPermissionProvider(),
      savedStateStorage = TestSavedStateStorage().apply {
        setJellyseerrCredentials(JellyseerrAccountFactory.cup10())
      },
    )

    assertFailsWith<AppException.Unauthorized> {
      client.post<JellyseerrRequestMediaBodyApi, JellyseerrRequestMediaResponse>(
        url = "http://localhost:5055/api/v1/request",
        body = JellyseerrRequestMediaBodyApiFactory.movie(),
      )
    }
  }

  @Test
  fun `test reAuthentication without account throws InvalidCredentials`() = runTest {
    engine = MockEngine {
      respond(
        content = "Failed to authenticate",
        status = HttpStatusCode.Unauthorized,
      )
    }

    client = SeerrClient(
      engine = engine,
      config = config,
      permissionProvider = TestPermissionProvider(),
      savedStateStorage = TestSavedStateStorage(),
    )

    assertFailsWith<AppException.Unauthorized> {
      client.post<JellyseerrRequestMediaBodyApi, JellyseerrRequestMediaResponse>(
        url = "http://localhost:5055/api/v1/request",
        body = JellyseerrRequestMediaBodyApiFactory.movie(),
      )
    }
  }

  @Test
  fun `test any seerr request with private ip and disabled nearby devices permission`() = runTest {
    engine = MockEngine {
      respond(
        content = "Failed to authenticate",
        status = HttpStatusCode.Unauthorized,
      )
    }

    client = SeerrClient(
      engine = engine,
      config = config,
      permissionProvider = TestPermissionProvider(
        hasPermission = false,
      ),
      savedStateStorage = TestSavedStateStorage(),
    )

    assertFailsWith<AppException.MissingLocalNetworkAccess> {
      client.post<JellyseerrRequestMediaBodyApi, JellyseerrRequestMediaResponse>(
        url = "http://localhost:5055/api/v1/request",
        body = JellyseerrRequestMediaBodyApiFactory.movie(),
      )
    }
  }

  @Test
  fun `test does not show error with not private ip and disabled nearby devices permission`() =
    runTest {
      val response = JellyseerrRequestMediaResponseFactory.movie().encodeToString()

      engine = MockEngine {
        respond(
          content = response,
          status = HttpStatusCode.OK,
        )
      }

      client = SeerrClient(
        engine = engine,
        config = config,
        permissionProvider = TestPermissionProvider(
          hasPermission = false,
        ),
        savedStateStorage = TestSavedStateStorage(),
      )

      val result = client.post<JellyseerrRequestMediaBodyApi, JellyseerrRequestMediaResponse>(
        url = "https://seerr.instance:5055/api/v1/request",
        body = JellyseerrRequestMediaBodyApiFactory.movie(),
      )

      result shouldBe JellyseerrRequestMediaResponseFactory.movie()
    }
}
