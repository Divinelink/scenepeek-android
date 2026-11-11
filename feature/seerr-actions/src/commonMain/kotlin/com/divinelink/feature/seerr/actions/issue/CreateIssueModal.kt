package com.divinelink.feature.seerr.actions.issue

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.divinelink.core.designsystem.theme.dimensions
import com.divinelink.core.model.jellyseerr.issue.SeerrIssueType
import com.divinelink.core.model.jellyseerr.media.JellyseerrMediaInfo
import com.divinelink.core.model.media.MediaItem
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.dropdown.LCEState
import com.divinelink.core.ui.dropdown.LceDropdownMenu
import com.divinelink.core.ui.list.LazyColumnWithBottomActions
import com.divinelink.core.ui.modal.ScenePeekBottomSheet
import com.divinelink.core.ui.resources.core_ui_cancel
import com.divinelink.core.ui.resources.report_an_issue
import com.divinelink.core.ui.resources.whats_wrong
import com.divinelink.core.ui.snackbar.SnackbarMessageHandler
import com.divinelink.core.ui.text.SeerrGradientText
import com.divinelink.feature.seerr.actions.resources.Res
import com.divinelink.feature.seerr.actions.resources.issue_type
import com.divinelink.feature.seerr.actions.resources.submit_issue
import com.divinelink.feature.seerr.actions.resources.whats_wrong_details
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateIssueModal(
  seerrInfo: JellyseerrMediaInfo,
  viewModel: CreateIssueViewModel = koinViewModel {
    parametersOf(seerrInfo)
  },
  media: MediaItem.Media,
  visible: Boolean,
  onDismissRequest: () -> Unit,
) {
  val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  SnackbarMessageHandler(
    snackbarMessage = state.snackbarMessage,
    onDismissSnackbar = { viewModel.action(CreateIssueAction.DismissSnackbar) },
    onShowMessage = { onDismissRequest() },
  )

  ScenePeekBottomSheet(
    isVisible = visible,
    onDismissRequest = onDismissRequest,
    sheetState = sheetState,
    content = {
      LazyColumnWithBottomActions(
        loading = state.loading,
        content = {
          item {
            SeerrGradientText(
              modifier = Modifier.padding(horizontal = MaterialTheme.dimensions.keyline_16),
              text = stringResource(UiString.report_an_issue),
            )
            Spacer(modifier = Modifier.height(MaterialTheme.dimensions.keyline_4))
            Text(
              modifier = Modifier.padding(horizontal = MaterialTheme.dimensions.keyline_16),
              text = media.name,
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(MaterialTheme.dimensions.keyline_8))
          }

          item {
            Spacer(modifier = Modifier.height(MaterialTheme.dimensions.keyline_32))
            LceDropdownMenu(
              modifier = Modifier.padding(horizontal = MaterialTheme.dimensions.keyline_16),
              enabled = true,
              options = SeerrIssueType.entries,
              currentInstance = state.issueType,
              label = { Text(text = stringResource(Res.string.issue_type)) },
              displayText = { stringResource(it.label) },
              onUpdate = { type ->
                viewModel.action(CreateIssueAction.SelectIssueType(type))
              },
            )
          }

          item {
            Spacer(modifier = Modifier.height(MaterialTheme.dimensions.keyline_16))
            OutlinedTextField(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.dimensions.keyline_16),
              keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
              ),
              value = (state.comment as? LCEState.Content<String>)?.data ?: "",
              singleLine = false,
              onValueChange = {
                viewModel.action(CreateIssueAction.UpdateIssueComment(it))
              },
              label = { Text(text = stringResource(UiString.whats_wrong)) },
              placeholder = { Text(text = stringResource(Res.string.whats_wrong_details)) },
              isError = (state.comment as? LCEState.Content)?.data?.isEmpty() == true,
            )
          }
        },
        actions = {
          TextButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onDismissRequest() },
          ) { Text(stringResource(UiString.core_ui_cancel)) }

          Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = state.submitEnabled,
            onClick = { viewModel.action(CreateIssueAction.SubmitIssue) },
          ) {
            Text(stringResource(Res.string.submit_issue))
          }
        },
      )
    },
  )
}
