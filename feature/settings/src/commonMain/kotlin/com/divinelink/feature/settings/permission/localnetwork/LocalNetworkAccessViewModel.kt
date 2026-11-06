package com.divinelink.feature.settings.permission.localnetwork

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.divinelink.core.data.network.NetworkPermissionManager
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class LocalNetworkAccessViewModel(
  private val permissionManager: NetworkPermissionManager,
) : ViewModel() {

  private val _askLocalNetworkPermission = Channel<Unit>()
  val askLocalNetworkPermission: Flow<Unit> = _askLocalNetworkPermission.receiveAsFlow()

  private val _navigateUp = Channel<Unit>()
  val navigateUp: Flow<Unit> = _navigateUp.receiveAsFlow()

  fun action(action: LocalNetworkAccessAction) {
    when (action) {
      LocalNetworkAccessAction.AskLocalNetworkPermission -> handleAskLocalNetworkPermission()
      LocalNetworkAccessAction.DismissPermission -> handleDismissPermission()
      is LocalNetworkAccessAction.Resumed -> handleResumed(action)
    }
  }

  private fun handleAskLocalNetworkPermission() = viewModelScope.launch {
    _askLocalNetworkPermission.send(Unit)
  }

  private fun handleDismissPermission() = viewModelScope.launch {
    permissionManager.clearIsLocalNetworkAccessRequired()
    delay(100.milliseconds)
    _navigateUp.send(Unit)
  }

  private fun handleResumed(action: LocalNetworkAccessAction.Resumed) = viewModelScope.launch {
    if (action.hasLocalNetworkAccessPermission) {
      permissionManager.clearIsLocalNetworkAccessRequired()
      _navigateUp.send(Unit)
    }
  }
}
