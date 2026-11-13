package com.divinelink.core.data.jellyseerr.repository

import com.divinelink.core.commons.data
import com.divinelink.core.commons.domain.DispatcherProvider
import com.divinelink.core.data.auth.AuthRepository
import com.divinelink.core.data.jellyseerr.mapper.map
import com.divinelink.core.database.media.dao.MediaDao
import com.divinelink.core.model.filter.MediaRequestFilter
import com.divinelink.core.model.jellyseerr.JellyseerrProfile
import com.divinelink.core.model.jellyseerr.JellyseerrRequests
import com.divinelink.core.model.jellyseerr.issue.SeerrIssueType
import com.divinelink.core.model.jellyseerr.login.SeerrLoginData
import com.divinelink.core.model.jellyseerr.media.JellyseerrMediaInfo
import com.divinelink.core.model.jellyseerr.media.JellyseerrRequest
import com.divinelink.core.model.jellyseerr.request.MediaRequestResult
import com.divinelink.core.model.jellyseerr.request.RequestStatusUpdate
import com.divinelink.core.model.jellyseerr.server.ServerInstance
import com.divinelink.core.model.jellyseerr.server.ServerInstanceDetails
import com.divinelink.core.network.Resource
import com.divinelink.core.network.jellyseerr.mapper.map
import com.divinelink.core.network.jellyseerr.mapper.movie.map
import com.divinelink.core.network.jellyseerr.mapper.requests.map
import com.divinelink.core.network.jellyseerr.mapper.server.radarr.map
import com.divinelink.core.network.jellyseerr.mapper.server.sonarr.map
import com.divinelink.core.network.jellyseerr.mapper.tv.map
import com.divinelink.core.network.jellyseerr.model.JellyseerrEditRequestMediaBodyApi
import com.divinelink.core.network.jellyseerr.model.JellyseerrRequestMediaBodyApi
import com.divinelink.core.network.jellyseerr.model.issue.SeerrIssueRequest
import com.divinelink.core.network.jellyseerr.service.SeerrService
import com.divinelink.core.network.networkBoundResource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ProdSeerrRepository(
  private val service: SeerrService,
  private val authRepository: AuthRepository,
  private val mediaDao: MediaDao,
  val dispatcher: DispatcherProvider,
) : SeerrRepository {

  override suspend fun signIn(login: SeerrLoginData): Result<Unit> = service.signIn(login)

  override suspend fun getJellyseerrProfile(
    refresh: Boolean,
    address: String,
  ): Flow<Resource<JellyseerrProfile?>> = networkBoundResource(
    query = {
      authRepository.selectedJellyseerrProfile
    },
    fetch = {
      service.fetchProfile(address).first().map(address)
    },
    saveFetchResult = { remoteData ->
      authRepository.updateJellyseerrProfile(remoteData)
    },
    shouldFetch = { refresh },
  )

  override suspend fun logout(address: String): Result<Unit> = service.logout(address)
    .map { Result.success(Unit) }

  override suspend fun requestMedia(
    body: JellyseerrRequestMediaBodyApi,
  ): Flow<Result<MediaRequestResult>> = service
    .requestMedia(body)
    .map {
      val result = it.map()

      result.mediaInfo.seasons.let { seasons ->
        mediaDao.updateSeasonStatus(
          mediaId = body.mediaId,
          seasons = seasons,
          override = false,
        )
      }

      Result.success(it.map())
    }

  override suspend fun deleteRequest(requestId: Int): Result<Unit> = service
    .deleteRequest(requestId)

  override suspend fun deleteMedia(mediaId: Long): Result<Unit> = service
    .deleteMedia(mediaId)

  override suspend fun deleteFile(mediaId: Long): Result<Unit> = service.deleteFile(mediaId)

  override suspend fun getRequestDetails(requestId: Int): Flow<Result<JellyseerrRequest>> = service
    .getRequestDetails(requestId)
    .map {
      val result = it.getOrNull()

      if (result != null) {
        Result.success(result.map())
      } else {
        Result.failure(Exception("Request details not found"))
      }
    }

  override suspend fun getMovieDetails(mediaId: Long): Flow<JellyseerrMediaInfo?> = service
    .getMovieDetails(mediaId)
    .map { it.getOrNull()?.mediaInfo?.map() }

  override suspend fun getTvDetails(mediaId: Long): Flow<JellyseerrMediaInfo?> = service
    .getTvDetails(mediaId)
    .map {
      val mediaInfo = it.getOrNull()?.mediaInfo?.map()

      val seasons = mediaInfo?.seasons ?: emptyList()
      mediaDao.updateSeasonStatus(
        mediaId = mediaId,
        seasons = seasons,
        override = true,
      )

      mediaInfo
    }

  override suspend fun getRadarrInstances(): Result<List<ServerInstance>> = service
    .getRadarrInstances()
    .map { it.map() }

  override suspend fun getSonarrInstances(): Result<List<ServerInstance>> = service
    .getSonarrInstances()
    .map { it.map() }

  override suspend fun getRadarrInstanceDetails(id: Int): Result<ServerInstanceDetails> = service
    .getRadarrInstanceDetails(id)
    .map { it.map() }

  override suspend fun getSonarrInstanceDetails(id: Int): Result<ServerInstanceDetails> = service
    .getSonarrInstanceDetails(id)
    .map { it.map() }

  override suspend fun getRequests(
    page: Int,
    filter: MediaRequestFilter,
  ): Flow<Result<JellyseerrRequests>> = service
    .getRequests(
      skip = (page - 1) * 5,
      filter = filter,
    )
    .map { Result.success(it.data.map()) }

  override suspend fun updateRequestStatus(
    requestId: Int,
    status: RequestStatusUpdate,
  ): Result<JellyseerrRequest> = service
    .updateRequestStatus(
      requestId = requestId,
      status = status,
    ).map { it.map() }

  override suspend fun retryRequest(requestId: Int): Result<JellyseerrRequest> = service
    .retryRequest(requestId = requestId)
    .map { it.map() }

  override suspend fun editRequest(
    body: JellyseerrEditRequestMediaBodyApi,
  ): Flow<Result<JellyseerrRequest>> = service
    .updateRequest(body)
    .map { Result.success(it.data.map()) }

  override suspend fun createIssue(
    issueType: SeerrIssueType,
    mediaId: Long,
    comment: String,
    episode: Int?,
    season: Int?,
    userId: Int,
  ): Result<Unit> = service
    .createIssue(
      request = SeerrIssueRequest(
        issueType = issueType.type,
        message = comment,
        mediaId = mediaId,
        episode = episode,
        season = season,
        userId = userId,
      ),
    )
}
