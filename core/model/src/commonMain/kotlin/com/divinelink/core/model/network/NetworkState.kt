package com.divinelink.core.model.network

sealed interface NetworkState {
  sealed interface Online : NetworkState {
    data object Initial : Online
    data object Persistent : Online
  }

  data object ProxyActive : NetworkState

  sealed interface Offline : NetworkState {
    data object Initial : Offline
    data object Persistent : Offline
  }
}
