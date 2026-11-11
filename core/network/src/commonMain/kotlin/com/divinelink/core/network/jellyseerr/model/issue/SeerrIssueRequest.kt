package com.divinelink.core.network.jellyseerr.model.issue

import kotlinx.serialization.Serializable

@Serializable
data class SeerrIssueRequest(
  val issueType: Int,
  val message: String,
  val mediaId: Long,
  val userId: Int?,
)
