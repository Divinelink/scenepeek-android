package com.divinelink.feature.settings.app.network

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.divinelink.core.designsystem.component.ScenePeekLazyColumn
import com.divinelink.core.designsystem.theme.dimensions
import com.divinelink.core.model.network.ProxyType
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.core.ui.text.TextFieldMode
import com.divinelink.feature.settings.components.SettingsClickItem
import com.divinelink.feature.settings.components.SettingsDivider
import com.divinelink.feature.settings.components.SettingsInputTextItem
import com.divinelink.feature.settings.components.SettingsRadioPrefItem
import com.divinelink.feature.settings.components.SettingsScaffold
import com.divinelink.feature.settings.resources.Res
import com.divinelink.feature.settings.resources.check_connection
import com.divinelink.feature.settings.resources.network
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NetworkSettingsScreen(
  onNavigate: (Navigation) -> Unit,
  animatedVisibilityScope: AnimatedVisibilityScope,
  viewModel: NetworkSettingsViewModel = koinViewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  SettingsScaffold(
    animatedVisibilityScope = animatedVisibilityScope,
    title = stringResource(Res.string.network),
    onNavigationClick = { onNavigate.invoke(Navigation.Back) },
  ) {
    ScenePeekLazyColumn(
      modifier = Modifier,
    ) {
      item {
        SettingsClickItem(
          text = stringResource(Res.string.check_connection),
          onClick = viewModel::checkConnection,
        )
        SettingsDivider()
      }

      item {
        SettingsPrimaryText(
          text = "Connection",
        )
      }

      item {
        SettingsRadioPrefItem(
          title = "Use proxy",
          selectedOption = state.selectedProxy?.type ?: ProxyType.NONE,
          displayText = { it.name },
          listItems = ProxyType.entries,
          summary = "Tunnels TMDB network traffic",
          onSelected = viewModel::updateProxy,
        )
      }

      when (state.selectedProxy?.type) {
        ProxyType.NONE -> Unit
        ProxyType.SOCKS5 -> item {
          Socks5Content(
            type = ProxyType.SOCKS5,
            port = state.selectedProxy?.port,
            host = state.selectedProxy?.host,
            onSetPort = viewModel::updatePort,
            onSetHost = viewModel::updateHost,
          )
        }
        ProxyType.HTTPS -> item {
          Socks5Content(
            type = ProxyType.HTTPS,
            port = state.selectedProxy?.port,
            host = state.selectedProxy?.host,
            onSetPort = viewModel::updatePort,
            onSetHost = viewModel::updateHost,
          )
        }

        null -> Unit
      }
    }
  }
}

@Composable
fun SettingsPrimaryText(
  text: String,
) {
  Text(
    modifier = Modifier
      .padding(
        vertical = MaterialTheme.dimensions.keyline_8,
        horizontal = MaterialTheme.dimensions.keyline_16,
      ),
    text = text,
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.primary,
  )
}


@Composable
private fun Socks5Content(
  type: ProxyType,
  port: Int?,
  host: String?,
  onSetPort: (String) -> Unit,
  onSetHost: (String) -> Unit,
) {
  SettingsDivider()

  SettingsPrimaryText(
    text = stringResource(type.resource),
  )

  SettingsInputTextItem(
    title = "Host",
    summary = "Hostname or IP address",
    value = host,
    onValueChange = onSetHost,
  )

  SettingsInputTextItem(
    title = "Port",
    value = port?.toString() ?: "",
    mode = TextFieldMode.NUMBERS_ONLY,
    characterLimit = 5,
    onValueChange = onSetPort,
  )
}
