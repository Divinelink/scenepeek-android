package com.divinelink.feature.settings.app.network

import com.divinelink.core.model.DisplayMessage
import com.divinelink.core.model.network.ProxyType
import com.divinelink.core.model.preferences.ProxyConfig
import com.divinelink.core.ui.snackbar.SnackbarMessage

data class NetworkSettingsUiState(
  val loading: Boolean,
  val config: ProxyConfig,
  val allowSave: Boolean,
  val displayMessage: DisplayMessage?,
  val snackbarMessage: SnackbarMessage?,
) {
  companion object {
    val initial = NetworkSettingsUiState(
      loading = false,
      config = ProxyConfig.initial,
      allowSave = false,
      displayMessage = null,
      snackbarMessage = null,
    )
  }

  val hasValidFields
    get() = config.type == ProxyType.NONE || (config.port != null && !config.host.isNullOrBlank())

  val canResetFields
    get() = config.type != ProxyType.NONE
}
