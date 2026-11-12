package com.divinelink.core.data.jellyseerr.repository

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
import com.divinelink.core.network.jellyseerr.model.JellyseerrEditRequestMediaBodyApi
import com.divinelink.core.network.jellyseerr.model.JellyseerrRequestMediaBodyApi
import kotlinx.coroutines.flow.Flow

interface SeerrRepository {

  suspend fun signIn(login: SeerrLoginData): Result<Unit>

  suspend fun getJellyseerrProfile(
    refresh: Boolean,
    address: String,
  ): Flow<Resource<JellyseerrProfile?>>

  suspend fun logout(address: String): Result<Unit>

  suspend fun deleteRequest(requestId: Int): Result<Unit>

  suspend fun deleteMedia(mediaId: Long): Result<Unit>

  suspend fun deleteFile(mediaId: Long): Result<Unit>

  suspend fun requestMedia(body: JellyseerrRequestMediaBodyApi): Flow<Result<MediaRequestResult>>

  suspend fun getRequestDetails(requestId: Int): Flow<Result<JellyseerrRequest>>

  suspend fun getMovieDetails(mediaId: Long): Flow<JellyseerrMediaInfo?>

  suspend fun getTvDetails(mediaId: Long): Flow<JellyseerrMediaInfo?>

  suspend fun getRadarrInstances(): Result<List<ServerInstance>>

  suspend fun getSonarrInstances(): Result<List<ServerInstance>>

  suspend fun getRadarrInstanceDetails(id: Int): Result<ServerInstanceDetails>

  suspend fun getSonarrInstanceDetails(id: Int): Result<ServerInstanceDetails>

  suspend fun updateRequestStatus(
    requestId: Int,
    status: RequestStatusUpdate,
  ): Result<JellyseerrRequest>

  suspend fun retryRequest(requestId: Int): Result<JellyseerrRequest>

  suspend fun getRequests(
    page: Int,
    filter: MediaRequestFilter,
  ): Flow<Result<JellyseerrRequests>>

  suspend fun editRequest(body: JellyseerrEditRequestMediaBodyApi): Flow<Result<JellyseerrRequest>>

  suspend fun createIssue(
    issueType: SeerrIssueType,
    mediaId: Long,
    comment: String,
    episode: Int?,
    season: Int?,
    userId: Int,
  ): Result<Unit>
}
