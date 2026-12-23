package com.divinelink.feature.settings.app.network

import com.divinelink.core.model.preferences.ProxySettings

data class NetworkSettingsUiState(
  val loading: Boolean,
  val selectedProxy: ProxySettings?,
) {
  companion object {
    val initial = NetworkSettingsUiState(
      loading = false,
      selectedProxy = null,
    )
  }
}
