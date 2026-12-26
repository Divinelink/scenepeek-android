@file:Suppress("TooGenericExceptionCaught", "RethrowCaughtException", "LongMethod")

package com.divinelink.core.network.client

import com.divinelink.core.commons.Constants
import com.divinelink.core.commons.provider.BuildConfigProvider
import com.divinelink.core.datastore.PreferenceStorage
import com.divinelink.core.model.exception.AppException
import com.divinelink.core.network.client.error.ClientErrorResponse
import com.divinelink.core.network.client.error.extractErrorMessage
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

val localJson = Json {
  prettyPrint = true
  isLenient = true
  coerceInputValues = true
  ignoreUnknownKeys = true
  explicitNulls = false
}

private const val TIMEOUT_MILLIS = 30_000L

fun ktorClient(
  engine: HttpClientEngine,
  config: BuildConfigProvider,
  storage: PreferenceStorage? = null,
  scope: CoroutineScope? = null,
): HttpClient = HttpClient(
  engine = engine
    .configureProxy(scope = scope, storage = storage),
) {
  install(Logging) {
    logger = HttpLogger()
    level = if (config.isDebug) LogLevel.ALL else LogLevel.NONE
  }

  install(ContentNegotiation) {
    json(localJson)
  }

  defaultRequest {
    contentType(ContentType.Application.Json)
  }

  install(HttpTimeout) {
    requestTimeoutMillis = TIMEOUT_MILLIS
    connectTimeoutMillis = TIMEOUT_MILLIS
    socketTimeoutMillis = TIMEOUT_MILLIS
  }

  HttpResponseValidator {
    validateResponse { response ->
      if (!response.status.isSuccess()) {
        val statusCode = response.status.value
        val status = response.status.toString()
        val errorMessage = response.extractErrorMessage<ClientErrorResponse>() ?: status

        val error = when (statusCode) {
          HttpStatusCode.Unauthorized.value -> AppException.Unauthorized(errorMessage)
          HttpStatusCode.Forbidden.value -> AppException.Forbidden(errorMessage)
          HttpStatusCode.NotFound.value -> AppException.NotFound(errorMessage)
          HttpStatusCode.Conflict.value -> AppException.Conflict(errorMessage)
          HttpStatusCode.TooManyRequests.value -> AppException.TooManyRequests(errorMessage)
          HttpStatusCode.PayloadTooLarge.value -> AppException.PayloadTooLarge(errorMessage)
          in 500..599 -> AppException.ServerError(errorMessage)
          else -> AppException.BadRequest(errorMessage)
        }
        throw error
      }
    }

    handleResponseExceptionWithRequest { cause, request ->
      Napier.e("Exception occurred: $cause, URL: ${request.url}")
      val dataError = when (cause) {
        is SocketTimeoutException -> AppException.SocketTimeout(cause.toString())
        is ConnectTimeoutException -> AppException.ConnectionTimeout(cause.toString())
        is HttpRequestTimeoutException -> AppException.RequestTimeout(cause.toString())
        is SerializationException -> AppException.Serialization(cause.toString())
        is AppException -> cause
        else -> {
          when (cause::class.simpleName) {
            "SSLHandshakeException", "SSLException" -> AppException.Ssl(cause.toString())
            "ConnectException" -> AppException.Offline(cause.toString())
            "UnknownHostException" -> AppException.Offline(cause.toString())
            else -> {
              val message = cause.message?.lowercase() ?: ""
              when {
                message.contains("ssl") || message.contains("certificate") ->
                  AppException.Ssl(cause.toString())
                message.contains("connection") ||
                  message.contains("network") ||
                  message.contains("host") ||
                  message.contains("unreachable") -> AppException.Offline(cause.toString())
                else -> AppException.Unknown(cause.toString())
              }
            }
          }
        }
      }
      throw dataError
    }
  }
}

suspend inline fun <reified T : Any> HttpClient.get(url: String): T {
  try {
    val json = this.get(url).bodyAsText()

    return localJson.decodeFromString<T>(json)
  } catch (e: Exception) {
    Napier.e("${e.message}")
    throw e
  }
}

@OptIn(InternalSerializationApi::class)
suspend inline fun <reified T : Any, reified V : Any> HttpClient.post(
  url: String,
  body: T,
): V {
  try {
    val response = this.post(url) { setBody(body) }

    val json = response.bodyAsText()
    return localJson.decodeFromString(V::class.serializer(), json)
  } catch (e: ResponseException) {
    throw e
  } catch (e: Exception) {
    throw e
  }
}

@OptIn(InternalSerializationApi::class)
suspend inline fun <reified T : Any, reified V : Any> HttpClient.delete(
  url: String,
  body: T,
): V {
  try {
    val json = this.delete(url) { setBody(body) }.bodyAsText()

    return localJson.decodeFromString(V::class.serializer(), json)
  } catch (e: ResponseException) {
    throw e
  } catch (e: Exception) {
    throw e
  }
}

@OptIn(InternalSerializationApi::class)
suspend inline fun <reified T : Any> HttpClient.delete(url: String): T {
  try {
    val json = this.delete(url).bodyAsTextOrNull() ?: Constants.EMPTY_JSON_RESPONSE

    return localJson.decodeFromString(T::class.serializer(), json)
  } catch (e: ResponseException) {
    throw e
  } catch (e: Exception) {
    throw e
  }
}

@OptIn(InternalSerializationApi::class)
suspend inline fun <reified T : Any, reified V : Any> HttpClient.put(
  url: String,
  body: T,
): V {
  try {
    val response = this.put(url) { setBody(body) }

    val json = response.bodyAsText()
    return localJson.decodeFromString(V::class.serializer(), json)
  } catch (e: ResponseException) {
    throw e
  } catch (e: Exception) {
    throw e
  }
}

suspend inline fun HttpResponse.bodyAsTextOrNull(): String? = when (status) {
  HttpStatusCode.NoContent -> null
  else -> bodyAsText()
}
