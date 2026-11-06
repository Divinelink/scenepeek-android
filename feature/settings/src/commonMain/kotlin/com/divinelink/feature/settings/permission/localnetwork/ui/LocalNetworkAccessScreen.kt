package com.divinelink.feature.settings.permission.localnetwork.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.core.scaffold.PersistentScaffold
import com.divinelink.core.scaffold.rememberScaffoldState
import com.divinelink.core.ui.manager.Permission
import com.divinelink.core.ui.manager.rememberPermissionsManager
import com.divinelink.feature.settings.permission.localnetwork.LocalNetworkAccessAction
import com.divinelink.feature.settings.permission.localnetwork.LocalNetworkAccessViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AnimatedVisibilityScope.LocalNetworkAccessScreen(
  onNavigate: (Navigation) -> Unit,
  viewModel: LocalNetworkAccessViewModel = koinViewModel(),
) {
  val permissions = rememberPermissionsManager()
  val launcher = permissions.getLauncher { granted ->
    if (granted) {
      onNavigate(Navigation.Back)
    }
  }

  LaunchedEffect(Unit) {
    viewModel.askLocalNetworkPermission.collect {
      if (!permissions.checkPermission(Permission.LocalNetwork)) {
        launcher.launch(Permission.LocalNetwork)
      }
    }
  }

  LaunchedEffect(Unit) {
    viewModel.navigateUp.collect {
      onNavigate(Navigation.Back)
    }
  }

  NavigationBackHandler(
    state = rememberNavigationEventState(NavigationEventInfo.None),
    onBackCompleted = {
      viewModel.action(LocalNetworkAccessAction.DismissPermission)
    },
  )

  rememberScaffoldState(
    animatedVisibilityScope = this,
  ).PersistentScaffold(
    modifier = Modifier
      .fillMaxSize(),
  ) {
    Column {
      Spacer(modifier = Modifier.padding(top = it.calculateTopPadding()))

      LocalNetworkAccessContent(
        action = viewModel::action,
      )
    }
  }
}
