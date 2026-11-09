package com.divinelink.core.network.jellyseerr.model.issue

data class SeerrIssueRequest(
  val issueType: Int,
  val message: String,
  val mediaId: Long,
  val userId: Int?,
)
