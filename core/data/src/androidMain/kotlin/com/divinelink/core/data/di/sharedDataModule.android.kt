package com.divinelink.core.data.di

import com.divinelink.core.data.app.InstallSourceDetector
import com.divinelink.core.data.network.AndroidNetworkPermissionManager
import com.divinelink.core.data.network.ConnectivityManagerNetworkMonitor
import com.divinelink.core.data.network.NetworkMonitor
import com.divinelink.core.data.network.NetworkPermissionManager
import com.divinelink.core.network.provider.PermissionProvider
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual val sharedDataModule = module {
  singleOf(::ConnectivityManagerNetworkMonitor) { bind<NetworkMonitor>() }
  singleOf(::AndroidNetworkPermissionManager) { bind<PermissionProvider>() }
  singleOf(::AndroidNetworkPermissionManager) { bind<NetworkPermissionManager>() }
  singleOf(::InstallSourceDetector)
}
