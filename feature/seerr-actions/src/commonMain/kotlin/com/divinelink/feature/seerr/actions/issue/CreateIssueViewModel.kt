package com.divinelink.feature.seerr.actions.issue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.divinelink.core.data.auth.AuthRepository
import com.divinelink.core.data.jellyseerr.repository.SeerrRepository
import com.divinelink.core.data.media.repository.MediaRepository
import com.divinelink.core.model.UIText
import com.divinelink.core.model.jellyseerr.issue.SeerrIssueType
import com.divinelink.core.model.jellyseerr.media.JellyseerrMediaInfo
import com.divinelink.core.model.media.MediaItem
import com.divinelink.core.model.media.MediaType
import com.divinelink.core.ui.dropdown.LCEState
import com.divinelink.core.ui.snackbar.SnackbarMessage
import com.divinelink.feature.seerr.actions.resources.Res
import com.divinelink.feature.seerr.actions.resources.issue_report_submit_failure
import com.divinelink.feature.seerr.actions.resources.issue_report_submit_success
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CreateIssueViewModel(
  seerrInfo: JellyseerrMediaInfo,
  media: MediaItem.Media,
  private val repository: SeerrRepository,
  mediaRepository: MediaRepository,
  authRepository: AuthRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(
    CreateIssueUiState.initial(
      seerrMediaInfo = seerrInfo,
      media = media,
    ),
  )
  val uiState = _uiState.asStateFlow()

  init {
    authRepository
      .selectedJellyseerrProfile
      .onEach { profile ->
        _uiState.update { state ->
          state.copy(
            seerrProfileId = profile?.id,
          )
        }
      }
      .launchIn(viewModelScope)

    if (uiState.value.media.mediaType == MediaType.TV) {
      viewModelScope.launch {
        mediaRepository
          .fetchTvSeasons(id = uiState.value.media.id)
          .onEach { result ->
            result.onSuccess { seasons ->
              _uiState.update { state ->
                state.copy(
                  seasons = seasons,
                )
              }

              val availableSeasons = uiState.value.availableSeasons
              if (availableSeasons.size == 1) {
                handleSelectAffectedSeason(SelectionMode.Specific(availableSeasons.first().value))
              } else if (availableSeasons.size > 1) {
                handleSelectAffectedSeason(SelectionMode.All)
              }
            }
          }
          .launchIn(viewModelScope)
      }
    }
  }

  fun action(action: CreateIssueAction) {
    when (action) {
      is CreateIssueAction.SelectIssueType -> handleSelectIssueType(action.type)
      is CreateIssueAction.UpdateIssueComment -> handleUpdateIssueComment(action)
      is CreateIssueAction.SelectAffectedSeason -> handleSelectAffectedSeason(action.season)
      is CreateIssueAction.SelectAffectedEpisode -> handleSelectAffectedEpisode(action.episode)
      is CreateIssueAction.SubmitIssue -> handleSubmitIssue()
      is CreateIssueAction.DismissSnackbar -> handleDismissSnackbar()
    }
  }

  private fun handleSubmitIssue() {
    viewModelScope.launch {
      val state = uiState.value
      val issueType = state.issueType as? LCEState.Content ?: return@launch
      val comment = state.comment as? LCEState.Content ?: return@launch
      val episode = (state.selectedEpisode as? LCEState.Content)?.data?.value
      val season = (state.selectedSeason as? LCEState.Content)?.data?.value
      val userId = state.seerrProfileId ?: return@launch

      _uiState.update { it.copy(loading = true) }

      repository.createIssue(
        issueType = issueType.data,
        mediaId = state.seerrMediaInfo.mediaId,
        comment = comment.data,
        episode = episode,
        season = season,
        userId = userId,
      ).fold(
        onSuccess = {
          val defaultSeason = defaultSelectedSeason(state.availableSeasons)

          _uiState.update { state ->
            state.copy(
              snackbarMessage = SnackbarMessage.from(
                UIText.ResourceText(Res.string.issue_report_submit_success),
              ),
              loading = false,
              comment = LCEState.Idle,
              issueType = LCEState.Idle,
              selectedSeason = if (defaultSeason == null) {
                LCEState.Error
              } else {
                LCEState.Content(defaultSeason)
              },
              selectedEpisode = when (defaultSeason) {
                SelectionMode.All -> LCEState.Error
                is SelectionMode.Specific -> LCEState.Content(SelectionMode.All)
                null -> LCEState.Error
              },
            )
          }
        },
        onFailure = {
          _uiState.update { state ->
            state.copy(
              snackbarMessage = SnackbarMessage.from(
                UIText.ResourceText(Res.string.issue_report_submit_failure),
              ),
              loading = false,
            )
          }
        },
      )
    }
  }

  private fun handleSelectIssueType(type: SeerrIssueType) {
    _uiState.update { uiState ->
      uiState.copy(issueType = LCEState.Content(type))
    }
  }

  private fun handleUpdateIssueComment(action: CreateIssueAction.UpdateIssueComment) {
    _uiState.update { uiState ->
      uiState.copy(comment = LCEState.Content(action.comment))
    }
  }

  private fun handleSelectAffectedSeason(mode: SelectionMode) {
    _uiState.update { state ->
      state.copy(
        selectedSeason = LCEState.Content(mode),
        selectedEpisode = when (mode) {
          SelectionMode.All -> LCEState.Error
          is SelectionMode.Specific ->
            state
              .selectedEpisode
              .takeIf { it is LCEState.Content } ?: LCEState.Content(SelectionMode.All)
        },
      )
    }
  }

  private fun handleSelectAffectedEpisode(mode: SelectionMode) {
    _uiState.update { state ->
      state.copy(
        selectedEpisode = LCEState.Content(mode),
      )
    }
  }

  private fun handleDismissSnackbar() {
    _uiState.update { uiState ->
      uiState.copy(
        snackbarMessage = null,
      )
    }
  }

  private fun defaultSelectedSeason(availableSeasons: List<SelectionMode>): SelectionMode? =
    if (availableSeasons.size == 1) {
      SelectionMode.Specific(availableSeasons.first().value)
    } else if (availableSeasons.isEmpty()) {
      null
    } else {
      SelectionMode.All
    }
}

sealed class SelectionMode(open val value: Int) {
  data object All : SelectionMode(0)
  data class Specific(override val value: Int) : SelectionMode(value)
}
