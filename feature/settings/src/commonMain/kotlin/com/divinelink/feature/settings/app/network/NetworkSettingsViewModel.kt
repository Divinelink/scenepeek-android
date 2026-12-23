package com.divinelink.feature.settings.app.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.divinelink.core.data.preferences.PreferencesRepository
import com.divinelink.core.model.network.ProxyType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NetworkSettingsViewModel(
  private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(NetworkSettingsUiState.initial)
  val uiState: StateFlow<NetworkSettingsUiState> = _uiState.asStateFlow()

  init {
    preferencesRepository
      .proxySettings
      .onEach { proxy ->
        _uiState.update { state ->
          state.copy(
            selectedProxy = proxy,
          )
        }
      }
      .distinctUntilChanged()
      .launchIn(viewModelScope)
  }

  fun checkConnection() {

  }

  fun updateProxy(proxyType: ProxyType) {
    launchScoped {
      preferencesRepository.setProxyType(proxyType)
    }
  }

  fun updateHost(host: String) {
    val host = host.takeIf { it.isNotBlank() } ?: DEFAULT_HOST

    launchScoped {
      preferencesRepository.setProxyHost(host)
    }
  }

  fun updatePort(port: String) {
    val port = port.takeIf { it.isNotBlank() }?.toInt() ?: DEFAULT_PORT

    if (port in VALID_PORT_RANGE) {
      launchScoped {
        preferencesRepository.setProxyPort(port)
      }
    }
  }

  companion object {
    private const val DEFAULT_PORT = 9050
    private const val DEFAULT_HOST = "localhost"
    private val VALID_PORT_RANGE = 0..65535
  }
}

fun ViewModel.launchScoped(block: suspend () -> Unit) {
  viewModelScope.launch {
    block()
  }
}
