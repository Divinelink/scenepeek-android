package com.divinelink.core.network.jellyseerr.service

import com.divinelink.core.model.exception.MissingSeerrHostAddressException
import com.divinelink.core.model.filter.MediaRequestFilter
import com.divinelink.core.model.jellyseerr.login.SeerrLoginData
import com.divinelink.core.model.jellyseerr.request.RequestStatusUpdate
import com.divinelink.core.network.client.SeerrClient
import com.divinelink.core.network.client.SeerrClient.Companion.AUTH_ENDPOINT
import com.divinelink.core.network.jellyseerr.model.JellyseerrEditRequestMediaBodyApi
import com.divinelink.core.network.jellyseerr.model.JellyseerrLoginRequestBodyApi
import com.divinelink.core.network.jellyseerr.model.JellyseerrProfileResponse
import com.divinelink.core.network.jellyseerr.model.JellyseerrRequestMediaBodyApi
import com.divinelink.core.network.jellyseerr.model.JellyseerrRequestMediaResponse
import com.divinelink.core.network.jellyseerr.model.MediaInfoRequestResponse
import com.divinelink.core.network.jellyseerr.model.issue.SeerrIssueRequest
import com.divinelink.core.network.jellyseerr.model.movie.JellyseerrMovieDetailsResponse
import com.divinelink.core.network.jellyseerr.model.requests.MediaRequestsResponse
import com.divinelink.core.network.jellyseerr.model.server.radarr.RadarrInstanceDetailsResponse
import com.divinelink.core.network.jellyseerr.model.server.radarr.RadarrInstanceResponse
import com.divinelink.core.network.jellyseerr.model.server.sonarr.SonarrInstanceDetailsResponse
import com.divinelink.core.network.jellyseerr.model.server.sonarr.SonarrInstanceResponse
import com.divinelink.core.network.jellyseerr.model.toRequestBody
import com.divinelink.core.network.jellyseerr.model.tv.JellyseerrTvDetailsResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ProdSeerrService(private val restClient: SeerrClient) : SeerrService {

  override suspend fun signIn(login: SeerrLoginData): Result<Unit> = runCatching {
    val url = "${login.address.normalized}${AUTH_ENDPOINT}/${login.credentials.endpoint}"

    restClient.post<JellyseerrLoginRequestBodyApi, Unit>(
      url = url,
      body = login.credentials.toRequestBody(),
    )
  }

  override suspend fun fetchProfile(address: String): Flow<JellyseerrProfileResponse> = flow {
    val url = "$address$AUTH_ENDPOINT/me"

    val response = restClient.get<JellyseerrProfileResponse>(url = url)

    emit(response)
  }

  override suspend fun logout(address: String): Result<Unit> = runCatching {
    val url = "$address$AUTH_ENDPOINT/logout"

    restClient.post<Unit, Unit>(url = url, body = Unit)
  }

  override suspend fun requestMedia(
    body: JellyseerrRequestMediaBodyApi,
  ): Flow<JellyseerrRequestMediaResponse> = flow {
    requireNotNull(restClient.hostAddress) { throw MissingSeerrHostAddressException() }

    val url = "${restClient.hostAddress}/api/v1/request"

    val response = restClient.post<JellyseerrRequestMediaBodyApi, JellyseerrRequestMediaResponse>(
      url = url,
      body = body,
    )

    emit(response)
  }

  override suspend fun updateRequest(
    body: JellyseerrEditRequestMediaBodyApi,
  ): Flow<Result<MediaInfoRequestResponse>> = flow {
    requireNotNull(restClient.hostAddress) { throw MissingSeerrHostAddressException() }

    val url = "${restClient.hostAddress}/api/v1/request/${body.requestId}"

    val response = runCatching {
      restClient.put<JellyseerrEditRequestMediaBodyApi, MediaInfoRequestResponse>(
        url = url,
        body = body,
      )
    }

    emit(response)
  }

  override suspend fun getRequestDetails(requestId: Int): Flow<Result<MediaInfoRequestResponse>> =
    flow {
      val hostAddress = restClient.hostAddress
      if (hostAddress == null) {
        emit(Result.failure(MissingSeerrHostAddressException()))
        return@flow
      }

      val result = runCatching {
        val url = "${restClient.hostAddress}/api/v1/request/$requestId"
        restClient.get<MediaInfoRequestResponse>(url = url)
      }

      emit(result)
    }

  override suspend fun deleteRequest(mediaId: Int): Result<Unit> {
    val hostAddress = restClient.hostAddress
      ?: return Result.failure(MissingSeerrHostAddressException())

    return runCatching {
      val url = "$hostAddress/api/v1/request/$mediaId"
      restClient.delete<Unit>(url = url)
    }
  }

  /**
   * Removes a media item. The `MANAGE_REQUESTS` permission is required to perform this action.
   */
  override suspend fun deleteMedia(mediaId: Long): Result<Unit> {
    val hostAddress = restClient.hostAddress
      ?: return Result.failure(MissingSeerrHostAddressException())

    return runCatching {
      val url = "$hostAddress/api/v1/media/$mediaId"
      restClient.delete<Unit>(url = url)
    }
  }

  /**
   * Removes a media file from radarr/sonarr.
   */
  override suspend fun deleteFile(mediaId: Long): Result<Unit> {
    val hostAddress = restClient.hostAddress
      ?: return Result.failure(MissingSeerrHostAddressException())

    return runCatching {
      val url = "$hostAddress/api/v1/media/$mediaId/file"
      restClient.delete<Unit>(url = url)
    }
  }

  override suspend fun getMovieDetails(
    mediaId: Long,
  ): Flow<Result<JellyseerrMovieDetailsResponse>> = flow {
    val hostAddress = restClient.hostAddress
    if (hostAddress == null) {
      emit(Result.failure(MissingSeerrHostAddressException()))
      return@flow
    }

    val result = runCatching {
      val url = "${restClient.hostAddress}/api/v1/movie/$mediaId"
      restClient.get<JellyseerrMovieDetailsResponse>(url = url)
    }
    emit(result)
  }

  override suspend fun getTvDetails(mediaId: Long): Flow<Result<JellyseerrTvDetailsResponse>> =
    flow {
      val hostAddress = restClient.hostAddress
      if (hostAddress == null) {
        emit(Result.failure(MissingSeerrHostAddressException()))
        return@flow
      }

      val result = runCatching {
        val url = "${restClient.hostAddress}/api/v1/tv/$mediaId"
        restClient.get<JellyseerrTvDetailsResponse>(url = url)
      }
      emit(result)
    }

  override suspend fun getRadarrInstances(): Result<List<RadarrInstanceResponse>> = runCatching {
    val hostAddress = restClient.hostAddress ?: return Result.failure(
      MissingSeerrHostAddressException(),
    )

    return runCatching {
      val url = "$hostAddress/api/v1/service/radarr"
      restClient.get<List<RadarrInstanceResponse>>(url = url)
    }
  }

  override suspend fun getSonarrInstances(): Result<List<SonarrInstanceResponse>> = runCatching {
    val hostAddress = restClient.hostAddress ?: return Result.failure(
      MissingSeerrHostAddressException(),
    )

    return runCatching {
      val url = "$hostAddress/api/v1/service/sonarr"
      restClient.get<List<SonarrInstanceResponse>>(url = url)
    }
  }

  override suspend fun getRadarrInstanceDetails(id: Int): Result<RadarrInstanceDetailsResponse> {
    val hostAddress = restClient.hostAddress ?: return Result.failure(
      MissingSeerrHostAddressException(),
    )

    return runCatching {
      val url = "$hostAddress/api/v1/service/radarr/$id"
      restClient.get<RadarrInstanceDetailsResponse>(url = url)
    }
  }

  override suspend fun getSonarrInstanceDetails(id: Int): Result<SonarrInstanceDetailsResponse> {
    val hostAddress = restClient.hostAddress ?: return Result.failure(
      MissingSeerrHostAddressException(),
    )

    return runCatching {
      val url = "$hostAddress/api/v1/service/sonarr/$id"
      restClient.get<SonarrInstanceDetailsResponse>(url = url)
    }
  }

  override suspend fun getRequests(
    skip: Int,
    filter: MediaRequestFilter,
  ): Flow<Result<MediaRequestsResponse>> = flow {
    requireNotNull(restClient.hostAddress) { throw MissingSeerrHostAddressException() }

    val url = "${restClient.hostAddress}/api/v1/request" +
      "?filter=${filter.value}" +
      "&take=5" +
      "&skip=$skip"

    val result = runCatching { restClient.get<MediaRequestsResponse>(url = url) }
    emit(result)
  }

  override suspend fun updateRequestStatus(
    requestId: Int,
    status: RequestStatusUpdate,
  ): Result<MediaInfoRequestResponse> {
    requireNotNull(restClient.hostAddress) { throw MissingSeerrHostAddressException() }

    val url = "${restClient.hostAddress}/api/v1/request/$requestId/${status.value}"

    return runCatching { restClient.post<Unit, MediaInfoRequestResponse>(url = url, body = Unit) }
  }

  override suspend fun retryRequest(requestId: Int): Result<MediaInfoRequestResponse> {
    requireNotNull(restClient.hostAddress) { throw MissingSeerrHostAddressException() }

    val url = "${restClient.hostAddress}/api/v1/request/$requestId/retry"

    return runCatching { restClient.post<Unit, MediaInfoRequestResponse>(url = url, body = Unit) }
  }

  override suspend fun createIssue(request: SeerrIssueRequest): Result<Unit> = runCatching {
    requireNotNull(restClient.hostAddress) { throw MissingSeerrHostAddressException() }

    val url = "${restClient.hostAddress}/api/v1/issue"

    restClient.post<SeerrIssueRequest, Unit>(
      url = url,
      body = request,
    )
  }
}
