package com.divinelink.feature.seerr.actions.issue

import com.divinelink.core.model.jellyseerr.issue.SeerrIssueType
import com.divinelink.core.model.jellyseerr.media.JellyseerrMediaInfo
import com.divinelink.core.ui.dropdown.LCEState
import com.divinelink.core.ui.snackbar.SnackbarMessage

data class CreateIssueUiState(
  val seerrMediaInfo: JellyseerrMediaInfo,
  val issueType: LCEState<SeerrIssueType>,
  val comment: LCEState<String>,
  val seerrProfileId: Int?,
  val snackbarMessage: SnackbarMessage?,
  val loading: Boolean,
) {
  companion object {
    fun initial(seerrMediaInfo: JellyseerrMediaInfo) = CreateIssueUiState(
      seerrMediaInfo = seerrMediaInfo,
      issueType = LCEState.Idle,
      comment = LCEState.Idle,
      seerrProfileId = null,
      snackbarMessage = null,
      loading = false,
    )
  }

  val submitEnabled: Boolean
    get() = comment is LCEState.Content &&
      comment.data.isNotEmpty() &&
      issueType is LCEState.Content
}
