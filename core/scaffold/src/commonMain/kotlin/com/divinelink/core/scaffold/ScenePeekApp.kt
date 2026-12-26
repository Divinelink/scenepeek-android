package com.divinelink.core.scaffold

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.divinelink.core.commons.provider.getBuildConfigProvider
import com.divinelink.core.designsystem.theme.AppTheme
import com.divinelink.core.model.UIText
import com.divinelink.core.model.config.ConfigMessage
import com.divinelink.core.model.network.NetworkState
import com.divinelink.core.model.network.ProxyType
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.core.ui.MainUiEvent
import com.divinelink.core.ui.MainUiState
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.components.LoadingContent
import com.divinelink.core.ui.components.dialog.AlertDialogUiState
import com.divinelink.core.ui.components.dialog.SimpleAlertDialog
import com.divinelink.core.ui.composition.LocalProvider
import com.divinelink.core.ui.manager.url.rememberUrlHandler
import com.divinelink.core.ui.network.AnnouncementPopup
import com.divinelink.core.ui.network.NetworkStatusIndicator
import com.divinelink.core.ui.resources.core_ui_okay
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val NETWORK_STATUS_ANIMATION_DURATION = 4000L

@Composable
fun ScenePeekApp(
  state: ScenePeekAppState,
  uiState: MainUiState,
  uiEvent: MainUiEvent,
  onConsumeEvent: () -> Unit,
) {
  val isOffline by state.isOffline.collectAsStateWithLifecycle()
  val showOnboarding by state.shouldShowOnboarding.collectAsStateWithLifecycle()
  val updateAvailable by state.updateAvailable.collectAsStateWithLifecycle()
  val isFirstLaunch by state.isInitialOnboarding.collectAsStateWithLifecycle()
  val theme by state.themePreferences.collectAsStateWithLifecycle()
  val announcement by state.announcement.collectAsStateWithLifecycle()
  val proxy by state.proxyConfig.collectAsStateWithLifecycle()
  val urlHandler = rememberUrlHandler()

  var networkState by remember { mutableStateOf<NetworkState>(NetworkState.Online.Persistent) }
  var announcementMessage by remember { mutableStateOf<ConfigMessage?>(null) }

  LaunchedEffect(proxy, isOffline) {
    when {
      isOffline -> {
        networkState = NetworkState.Offline.Initial
        delay(NETWORK_STATUS_ANIMATION_DURATION.milliseconds)
        if (isOffline && networkState is NetworkState.Offline.Initial) {
          networkState = NetworkState.Offline.Persistent
        }
      }
      proxy?.type != ProxyType.NONE && networkState !is NetworkState.Offline -> {
        networkState = NetworkState.ProxyActive
        delay(NETWORK_STATUS_ANIMATION_DURATION.milliseconds)
        networkState = if (isOffline) {
          NetworkState.Offline.Persistent
        } else {
          NetworkState.Online.Persistent
        }
      }
      else -> {
        if (networkState is NetworkState.Offline) {
          networkState = NetworkState.Online.Initial
          delay(NETWORK_STATUS_ANIMATION_DURATION.milliseconds)
          if (!isOffline && networkState is NetworkState.Online.Initial) {
            networkState = NetworkState.Online.Persistent
          }
        } else {
          networkState = NetworkState.Online.Persistent
        }
      }
    }
  }

  LaunchedEffect(uiEvent) {
    when (uiEvent) {
      MainUiEvent.None -> Unit
      is MainUiEvent.Navigate -> {
        state.navigate(uiEvent.route)
        onConsumeEvent()
      }
      is MainUiEvent.OpenInBrowser -> {
        urlHandler.openUrl(uiEvent.uri)
        onConsumeEvent()
      }
    }
  }

  LaunchedEffect(showOnboarding) {
    if (showOnboarding) {
      state.navigate(
        if (isFirstLaunch) {
          Navigation.Onboarding.FullScreenRoute
        } else {
          Navigation.Onboarding.ModalRoute
        },
      )
    }
  }

  LaunchedEffect(updateAvailable) {
    updateAvailable?.let {
      state.navigate(Navigation.UpdaterRoute)
    }
  }

  LaunchedEffect(announcement) {
    announcementMessage = announcement
  }

  AppTheme(theme = theme) {
    announcementMessage?.let { announcement ->
      if (announcement.dismissable) {
        SimpleAlertDialog(
          confirmClick = { state.dismissAnnouncement(announcement.id) },
          confirmText = UIText.ResourceText(UiString.core_ui_okay),
          uiState = AlertDialogUiState(
            title = null,
            text = UIText.StringText(announcement.content),
          ),
        )
      }
    }

    LocalProvider(
      snackbarHostState = state.snackbarHostState,
      coroutineScope = state.scope,
      clock = state.clock,
      buildConfigProvider = getBuildConfigProvider(),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        SharedTransitionLayout(
          modifier = Modifier.fillMaxSize().weight(1f),
        ) {
          state.sharedTransitionScope = this@SharedTransitionLayout
          ProvideScenePeekAppState(
            appState = state,
          ) {
            Surface(modifier = Modifier.fillMaxSize()) {
              when (uiState) {
                is MainUiState.Completed -> ScenePeekNavHost()
                MainUiState.Loading -> LoadingContent()
              }
            }
          }
        }
        announcementMessage?.let { message ->
          AnnouncementPopup(configMessage = message)
        }
        NetworkStatusIndicator(networkState = networkState)
      }
    }
  }
}
