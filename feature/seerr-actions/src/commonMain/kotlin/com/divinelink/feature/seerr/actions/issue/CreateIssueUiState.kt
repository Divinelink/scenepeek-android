package com.divinelink.feature.seerr.actions.issue

import com.divinelink.core.model.details.Season
import com.divinelink.core.model.details.exists
import com.divinelink.core.model.jellyseerr.issue.SeerrIssueType
import com.divinelink.core.model.jellyseerr.media.JellyseerrMediaInfo
import com.divinelink.core.model.media.MediaItem
import com.divinelink.core.ui.dropdown.LCEState
import com.divinelink.core.ui.snackbar.SnackbarMessage

data class CreateIssueUiState(
  val seerrMediaInfo: JellyseerrMediaInfo,
  val media: MediaItem.Media,
  val issueType: LCEState<SeerrIssueType>,
  val comment: LCEState<String>,
  val selectedSeason: LCEState<SelectionMode>,
  val selectedEpisode: LCEState<SelectionMode>,
  val seasons: List<Season>,
  val seerrProfileId: Int?,
  val snackbarMessage: SnackbarMessage?,
  val loading: Boolean,
) {
  companion object {
    fun initial(
      seerrMediaInfo: JellyseerrMediaInfo,
      media: MediaItem.Media,
    ) = CreateIssueUiState(
      seerrMediaInfo = seerrMediaInfo,
      media = media,
      issueType = LCEState.Idle,
      comment = LCEState.Idle,
      selectedSeason = LCEState.Error,
      selectedEpisode = LCEState.Error,
      seasons = emptyList(),
      seerrProfileId = null,
      snackbarMessage = null,
      loading = false,
    )
  }

  val submitEnabled: Boolean
    get() = comment is LCEState.Content &&
      comment.data.isNotEmpty() &&
      issueType is LCEState.Content

  val availableSeasons: List<SelectionMode>
    get() = buildList {
      val existingSeasons = seasons.filter { it.exists() }
      if (existingSeasons.size > 1) {
        add(SelectionMode.All)
      }

      existingSeasons.forEach {
        add(SelectionMode.Specific(it.seasonNumber))
      }
    }

  val availableEpisodes: List<SelectionMode>? = when (
    val season = selectedSeason as? LCEState.Content
  ) {
    null -> null
    else ->
      seasons
        .find { it.seasonNumber == season.data.value }
        ?.episodeCount
        ?.let { count ->
          listOf(SelectionMode.All) + (1..count).map { SelectionMode.Specific(it) }
        }
  }
}
