package com.divinelink.feature.settings.app.network

import com.divinelink.core.model.DisplayMessage
import com.divinelink.core.model.network.ProxyType
import com.divinelink.core.model.preferences.ProxyConfig
import com.divinelink.core.ui.snackbar.SnackbarMessage

data class NetworkSettingsUiState(
  val loading: Boolean,
  val testingConnection: Boolean,
  val savedConfig: ProxyConfig,
  val currentConfig: ProxyConfig,
  val allowSave: Boolean,
  val displayMessage: DisplayMessage?,
  val connectionStatus: DisplayMessage?,
  val snackbarMessage: SnackbarMessage?,
  val connectionSuccess: Boolean?,
) {
  companion object {
    val initial = NetworkSettingsUiState(
      loading = false,
      testingConnection = false,
      savedConfig = ProxyConfig.initial,
      currentConfig = ProxyConfig.initial,
      allowSave = false,
      connectionStatus = null,
      displayMessage = null,
      snackbarMessage = null,
      connectionSuccess = null,
    )
  }

  val hasValidFields
    get() = (
      currentConfig.type == ProxyType.NONE ||
        (currentConfig.port != null && !currentConfig.host.isNullOrBlank())
      ) &&
      currentConfig != savedConfig

  val canResetFields
    get() = currentConfig.type != ProxyType.NONE
}
