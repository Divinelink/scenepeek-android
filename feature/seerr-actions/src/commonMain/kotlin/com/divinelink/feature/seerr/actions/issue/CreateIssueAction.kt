package com.divinelink.feature.seerr.actions.issue

import com.divinelink.core.model.jellyseerr.issue.SeerrIssueType

sealed interface CreateIssueAction {
  data class SelectAffectedSeason(val season: SelectionMode) : CreateIssueAction
  data class SelectAffectedEpisode(val episode: SelectionMode) : CreateIssueAction
  data class SelectIssueType(val type: SeerrIssueType) : CreateIssueAction
  data class UpdateIssueComment(val comment: String) : CreateIssueAction
  data object SubmitIssue : CreateIssueAction
  data object DismissSnackbar : CreateIssueAction
}
