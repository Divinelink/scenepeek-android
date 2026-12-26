package com.divinelink.feature.settings.app.network

import com.divinelink.core.model.network.ProxyType

sealed interface NetworkSettingsAction {
  data class UpdateType(val type: ProxyType) : NetworkSettingsAction

  data class UpdateHost(val host: String) : NetworkSettingsAction
  data class UpdatePort(val port: String) : NetworkSettingsAction

  data object Reset : NetworkSettingsAction
  data object ValidateConnection : NetworkSettingsAction
  data object TestConnection : NetworkSettingsAction
  data object ConsumeConnectionStatus : NetworkSettingsAction
  data object ConsumeDisplayMessage : NetworkSettingsAction
  data object DismissSnackbar : NetworkSettingsAction
}
