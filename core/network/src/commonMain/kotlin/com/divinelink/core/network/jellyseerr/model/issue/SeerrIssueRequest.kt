package com.divinelink.core.network.jellyseerr.model.issue

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeerrIssueRequest(
  val issueType: Int,
  val message: String,
  val mediaId: Long,
  @SerialName("problemEpisode") val episode: Int?,
  @SerialName("problemSeason") val season: Int?,
  val userId: Int?,
)
