package com.divinelink.feature.settings.app.network

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.divinelink.core.designsystem.component.ScenePeekLazyColumn
import com.divinelink.core.designsystem.theme.dimensions
import com.divinelink.core.model.network.ProxyType
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.components.DisplayMessage
import com.divinelink.core.ui.components.DisplayMessageDuration
import com.divinelink.core.ui.dropdown.LCEState
import com.divinelink.core.ui.dropdown.LceDropdownMenu
import com.divinelink.core.ui.list.LazyColumnWithBottomActions
import com.divinelink.core.ui.modal.ScenePeekBottomSheet
import com.divinelink.core.ui.resources.core_ui_loading
import com.divinelink.core.ui.resources.core_ui_save
import com.divinelink.core.ui.resources.host
import com.divinelink.core.ui.resources.port
import com.divinelink.core.ui.resources.proxy
import com.divinelink.core.ui.resources.reset
import com.divinelink.core.ui.resources.test_connection
import com.divinelink.core.ui.resources.type
import com.divinelink.core.ui.snackbar.SnackbarMessageHandler
import com.divinelink.core.ui.text.ScenePeekOutlinedTextField
import com.divinelink.core.ui.text.TextFieldMode
import com.divinelink.feature.settings.components.SettingsClickItem
import com.divinelink.feature.settings.components.SettingsDivider
import com.divinelink.feature.settings.components.SettingsScaffold
import com.divinelink.feature.settings.resources.Res
import com.divinelink.feature.settings.resources.network
import com.divinelink.feature.settings.resources.proxy_status
import com.divinelink.feature.settings.resources.proxy_summary
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkSettingsScreen(
  onNavigate: (Navigation) -> Unit,
  animatedVisibilityScope: AnimatedVisibilityScope,
  viewModel: NetworkSettingsViewModel = koinViewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  var configureProxyModalVisible by rememberSaveable { mutableStateOf(false) }

  SnackbarMessageHandler(
    snackbarMessage = state.snackbarMessage,
    onShowMessage = { configureProxyModalVisible = false },
    onDismissSnackbar = { viewModel.action(NetworkSettingsAction.DismissSnackbar) },
  )

  ScenePeekBottomSheet(
    isVisible = configureProxyModalVisible,
    onDismissRequest = {
      viewModel.action(NetworkSettingsAction.ConsumeDisplayMessage)
      configureProxyModalVisible = false
    },
  ) {
    LazyColumnWithBottomActions(
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.keyline_8),
      loading = state.loading,
      content = {
        configureProxyContent(
          state = state,
          action = viewModel::action,
        )
      },
      actions = {
        Row(
          modifier = Modifier
            .fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.keyline_16),
        ) {
          TextButton(
            modifier = Modifier.weight(1f),
            enabled = state.canResetFields && !state.loading,
            content = { Text(stringResource(UiString.reset)) },
            onClick = { viewModel.action(NetworkSettingsAction.Reset) },
          )

          Button(
            modifier = Modifier.weight(1f),
            enabled = state.hasValidFields && !state.loading,
            content = {
              if (state.allowSave) {
                Text(stringResource(UiString.core_ui_save))
              } else {
                Text(stringResource(UiString.test_connection))
              }
            },
            onClick = { viewModel.action(NetworkSettingsAction.ValidateConnection) },
          )
        }
      },
    )
  }

  SettingsScaffold(
    animatedVisibilityScope = animatedVisibilityScope,
    title = stringResource(Res.string.network),
    onNavigationClick = { onNavigate.invoke(Navigation.Back) },
  ) {
    ScenePeekLazyColumn(
      modifier = Modifier,
    ) {
      item {
        DisplayMessage(
          message = state.connectionStatus,
          duration = DisplayMessageDuration.INDEFINITE,
          onTimeout = { viewModel.action(NetworkSettingsAction.ConsumeConnectionStatus) },
        )
      }

      item {
        SettingsClickItem(
          text = stringResource(UiString.test_connection),
          summary = if (state.testingConnection) {
            stringResource(UiString.core_ui_loading)
          } else {
            null
          },
          onClick = { viewModel.action(NetworkSettingsAction.TestConnection) },
        )
      }

      item {
        SettingsDivider()
      }

      item {
        SettingsClickItem(
          text = stringResource(UiString.proxy),
          summary = stringResource(Res.string.proxy_summary),
          onClick = { configureProxyModalVisible = true },
        )
      }

      item {
        AnimatedVisibility(
          visible = state.savedConfig.type != ProxyType.NONE,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(MaterialTheme.dimensions.keyline_16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.keyline_8),
          ) {
            Icon(
              imageVector = Icons.Filled.Shield,
              tint = MaterialTheme.colorScheme.primary,
              contentDescription = null,
            )
            Text(
              color = MaterialTheme.colorScheme.primary,
              style = MaterialTheme.typography.bodySmall,
              text = stringResource(
                Res.string.proxy_status,
                stringResource(state.savedConfig.type.resource),
              ),
            )
          }
        }
      }
    }
  }
}

fun LazyListScope.configureProxyContent(
  state: NetworkSettingsUiState,
  action: (NetworkSettingsAction) -> Unit,
) {
  item {
    DisplayMessage(
      message = state.displayMessage,
      onTimeout = { action(NetworkSettingsAction.ConsumeDisplayMessage) },
    )
  }

  item {
    Text(
      modifier = Modifier.padding(horizontal = MaterialTheme.dimensions.keyline_16),
      text = stringResource(UiString.proxy),
      style = MaterialTheme.typography.titleLarge,
    )
    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.keyline_16))
  }

  item {
    LceDropdownMenu(
      modifier = Modifier.padding(horizontal = MaterialTheme.dimensions.keyline_16),
      enabled = true,
      options = ProxyType.entries,
      currentInstance = LCEState.Content(state.currentConfig.type),
      label = { Text(text = stringResource(UiString.type)) },
      displayText = { stringResource(it.resource) },
      onUpdate = { type -> action(NetworkSettingsAction.UpdateType(type)) },
    )
  }

  item {
    AnimatedVisibility(state.currentConfig.type != ProxyType.NONE) {
      ScenePeekOutlinedTextField(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = MaterialTheme.dimensions.keyline_16),
        label = stringResource(UiString.host),
        value = state.currentConfig.host,
        onValueChange = { action(NetworkSettingsAction.UpdateHost(it)) },
        singleLine = true,
      )
    }
  }

  item {
    AnimatedVisibility(state.currentConfig.type != ProxyType.NONE) {
      ScenePeekOutlinedTextField(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = MaterialTheme.dimensions.keyline_16),
        mode = TextFieldMode.NUMBERS_ONLY,
        label = stringResource(UiString.port),
        charLimit = 5,
        value = state.currentConfig.port?.toString(),
        onValueChange = { action(NetworkSettingsAction.UpdatePort(it)) },
        singleLine = true,
      )
    }
  }

  item {
    Spacer(modifier = Modifier.height(MaterialTheme.dimensions.keyline_16))
  }
}
