package com.divinelink.core.data.di

import com.divinelink.core.data.app.InstallSourceDetector
import com.divinelink.core.data.network.NativeNetworkPermissionManager
import com.divinelink.core.data.network.NetworkMonitor
import com.divinelink.core.data.network.NetworkPermissionManager
import com.divinelink.core.network.provider.PermissionProvider
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual val sharedDataModule = module {
  singleOf(::IosConnectivityNetworkManager) { bind<NetworkMonitor>() }
  singleOf(::NativeNetworkPermissionManager) { bind<PermissionProvider>() }
  singleOf(::NativeNetworkPermissionManager) { bind<NetworkPermissionManager>() }
  singleOf(::InstallSourceDetector)
}
