package com.divinelink.feature.settings.permission.localnetwork.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.divinelink.core.model.UIText
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.core.scaffold.PersistentScaffold
import com.divinelink.core.scaffold.rememberScaffoldState
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.components.dialog.TwoButtonDialog
import com.divinelink.core.ui.components.dialog.TwoButtonDialogState
import com.divinelink.core.ui.manager.Permission
import com.divinelink.core.ui.manager.rememberPermissionsManager
import com.divinelink.core.ui.resources.access_your_local_network
import com.divinelink.core.ui.resources.core_ui_cancel
import com.divinelink.core.ui.resources.enable_local_permission_in_settings
import com.divinelink.feature.settings.permission.localnetwork.LocalNetworkAccessAction
import com.divinelink.feature.settings.permission.localnetwork.LocalNetworkAccessViewModel
import com.divinelink.feature.settings.resources.Res
import com.divinelink.feature.settings.resources.feature_settings_open_settings
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AnimatedVisibilityScope.LocalNetworkAccessScreen(
  onNavigate: (Navigation) -> Unit,
  viewModel: LocalNetworkAccessViewModel = koinViewModel(),
) {
  var shouldShowPermissionDialog by rememberSaveable { mutableStateOf(value = false) }
  val permissions = rememberPermissionsManager()
  val launcher = permissions.getLauncher { granted ->
    if (granted) {
      onNavigate(Navigation.Back)
    } else if (!permissions.shouldShowRequestPermissionRationale(Permission.LocalNetwork)) {
      shouldShowPermissionDialog = true
    }
  }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    val hasPermission = permissions.checkPermission(Permission.LocalNetwork)
    viewModel.action(LocalNetworkAccessAction.Resumed(hasPermission))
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

  if (shouldShowPermissionDialog) {
    TwoButtonDialog(
      state = TwoButtonDialogState(
        title = UIText.ResourceText(UiString.access_your_local_network),
        message = UIText.ResourceText(UiString.enable_local_permission_in_settings),
        confirmButtonText = UIText.ResourceText(Res.string.feature_settings_open_settings),
        dismissButtonText = UIText.ResourceText(UiString.core_ui_cancel),
      ),
      onConfirm = { permissions.openAppSettings() },
      onDismiss = { shouldShowPermissionDialog = false },
      onDismissRequest = { shouldShowPermissionDialog = false },
    )
  }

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
