package com.divinelink.feature.settings.permission.localnetwork

sealed interface LocalNetworkAccessAction {
  data object AskLocalNetworkPermission : LocalNetworkAccessAction
  data object DismissPermission : LocalNetworkAccessAction
  data class Resumed(val hasLocalNetworkAccessPermission: Boolean) : LocalNetworkAccessAction
}
