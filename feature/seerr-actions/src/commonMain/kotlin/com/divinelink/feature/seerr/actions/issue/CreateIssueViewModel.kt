package com.divinelink.feature.seerr.actions.issue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.divinelink.core.data.auth.AuthRepository
import com.divinelink.core.data.jellyseerr.repository.SeerrRepository
import com.divinelink.core.model.UIText
import com.divinelink.core.model.jellyseerr.issue.SeerrIssueType
import com.divinelink.core.model.jellyseerr.media.JellyseerrMediaInfo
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
  private val repository: SeerrRepository,
  authRepository: AuthRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(
    CreateIssueUiState.initial(
      seerrMediaInfo = seerrInfo,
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
  }

  fun action(action: CreateIssueAction) {
    when (action) {
      is CreateIssueAction.SelectIssueType -> handleSelectIssueType(action.type)
      is CreateIssueAction.UpdateIssueComment -> handleUpdateIssueComment(action)
      is CreateIssueAction.SubmitIssue -> handleSubmitIssue()
      is CreateIssueAction.DismissSnackbar -> handleDismissSnackbar()
    }
  }

  private fun handleSubmitIssue() {
    viewModelScope.launch {
      val state = uiState.value
      val issueType = state.issueType as? LCEState.Content ?: return@launch
      val comment = state.comment as? LCEState.Content ?: return@launch
      val userId = state.seerrProfileId ?: return@launch

      _uiState.update { it.copy(loading = true) }

      repository.createIssue(
        issueType = issueType.data,
        mediaId = state.seerrMediaInfo.mediaId,
        comment = comment.data,
        userId = userId,
      ).fold(
        onSuccess = {
          _uiState.update { state ->
            state.copy(
              snackbarMessage = SnackbarMessage.from(
                UIText.ResourceText(Res.string.issue_report_submit_success),
              ),
              loading = false,
              comment = LCEState.Idle,
              issueType = LCEState.Idle,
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

  private fun handleDismissSnackbar() {
    _uiState.update { uiState ->
      uiState.copy(
        snackbarMessage = null,
      )
    }
  }
}
