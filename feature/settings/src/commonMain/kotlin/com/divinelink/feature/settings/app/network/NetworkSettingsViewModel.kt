package com.divinelink.feature.settings.app.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.divinelink.core.data.network.NetworkRepository
import com.divinelink.core.data.preferences.PreferencesRepository
import com.divinelink.core.model.DisplayMessage
import com.divinelink.core.model.UIText
import com.divinelink.core.model.network.ProxyType
import com.divinelink.core.model.preferences.ProxyConfig
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.resources.connection_failed
import com.divinelink.core.ui.resources.online
import com.divinelink.core.ui.resources.saved_proxy_settings
import com.divinelink.core.ui.resources.test_failed
import com.divinelink.core.ui.resources.test_successful
import com.divinelink.core.ui.snackbar.SnackbarMessage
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
  private val networkRepository: NetworkRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(NetworkSettingsUiState.initial)
  val uiState: StateFlow<NetworkSettingsUiState> = _uiState.asStateFlow()

  init {
    preferencesRepository
      .proxyConfig
      .onEach { proxy ->
        _uiState.update { state ->
          state.copy(
            savedConfig = proxy,
            currentConfig = proxy,
            allowSave = proxy.type == ProxyType.NONE,
          )
        }
      }
      .distinctUntilChanged()
      .launchIn(viewModelScope)
  }

  fun action(action: NetworkSettingsAction) {
    when (action) {
      is NetworkSettingsAction.UpdateType -> handleUpdateType(action.type)
      is NetworkSettingsAction.UpdateHost -> handleUpdateHost(action.host)
      is NetworkSettingsAction.UpdatePort -> handleUpdatePort(action.port)
      is NetworkSettingsAction.Reset -> handleReset()
      NetworkSettingsAction.ValidateConnection -> handleValidateOrSaveConnection()
      NetworkSettingsAction.ConsumeDisplayMessage -> handleConsumeDisplayMessage()
      NetworkSettingsAction.DismissSnackbar -> handleDismissSnackbar()
      NetworkSettingsAction.ConsumeConnectionStatus -> handleConsumeConnectionStatus()
      NetworkSettingsAction.TestConnection -> handleTestConnection()
    }
  }

  private fun handleConsumeConnectionStatus() {
    _uiState.update { it.copy(connectionStatus = null) }
  }

  private fun handleConsumeDisplayMessage() {
    _uiState.update { it.copy(displayMessage = null) }
  }

  private fun handleDismissSnackbar() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  private fun handleTestConnection() = launchScoped {
    if (!_uiState.value.testingConnection) {
      _uiState.update {
        it.copy(
          testingConnection = true,
          connectionStatus = null,
        )
      }

      networkRepository
        .testConnection()
        .fold(
          onSuccess = {
            _uiState.update {
              it.copy(
                connectionStatus = DisplayMessage.Success(UIText.ResourceText(UiString.online)),
                testingConnection = false,
              )
            }
          },
          onFailure = {
            _uiState.update {
              it.copy(
                connectionStatus = DisplayMessage.Error(
                  UIText.ResourceText(UiString.connection_failed),
                ),
                testingConnection = false,
              )
            }
          },
        )
    }
  }

  private fun handleValidateOrSaveConnection() = launchScoped {
    val state = _uiState.value

    if (state.allowSave) {
      handleSaveProxyConfig(state.currentConfig)
    } else {
      _uiState.update { it.copy(loading = true) }

      networkRepository
        .testProxyConfig(config = _uiState.value.currentConfig)
        .fold(
          onSuccess = {
            _uiState.update {
              it.copy(
                loading = false,
                allowSave = true,
                displayMessage = DisplayMessage.Success(
                  UIText.ResourceText(UiString.test_successful),
                ),
              )
            }
          },
          onFailure = { error ->
            _uiState.update { state ->
              state.copy(
                loading = false,
                allowSave = false,
                displayMessage = DisplayMessage.Error(
                  error.message?.let { message -> UIText.StringText(message) }
                    ?: UIText.ResourceText(UiString.test_failed),
                ),
              )
            }
          },
        )
    }
  }

  private suspend fun handleSaveProxyConfig(config: ProxyConfig) {
    when (config.type) {
      ProxyType.NONE -> {
        preferencesRepository.setProxyType(config.type)
        showSavedProxySnackbar()
      }
      else -> {
        val host = config.host ?: return
        val port = config.port ?: return

        preferencesRepository.apply {
          setProxyHost(host)
          setProxyPort(port)
          setProxyType(config.type)
        }

        showSavedProxySnackbar()
      }
    }
  }

  private fun showSavedProxySnackbar() {
    _uiState.update {
      it.copy(
        snackbarMessage = SnackbarMessage.from(
          text = UIText.ResourceText(UiString.saved_proxy_settings),
        ),
      )
    }
  }

  private fun handleReset() {
    _uiState.update { state ->
      state.copy(
        currentConfig = state.currentConfig.copy(
          host = null,
          port = null,
          username = null,
          password = null,
        ),
      )
    }
  }

  private fun handleUpdateType(type: ProxyType) {
    _uiState.update { state ->
      state.copy(
        currentConfig = state.currentConfig.copy(type = type),
        allowSave = type == ProxyType.NONE,
      )
    }
  }

  private fun handleUpdateHost(host: String) {
    _uiState.update { state ->
      state.copy(
        currentConfig = state.currentConfig.copy(host = host),
        allowSave = false,
      )
    }
  }

  private fun handleUpdatePort(port: String?) {
    val port = port.takeIf { it?.isNotBlank() == true }?.toInt()

    _uiState.update { state ->
      state.copy(
        currentConfig = state.currentConfig.copy(port = port),
        allowSave = false,
      )
    }
  }
}

fun ViewModel.launchScoped(block: suspend () -> Unit) {
  viewModelScope.launch {
    block()
  }
}
