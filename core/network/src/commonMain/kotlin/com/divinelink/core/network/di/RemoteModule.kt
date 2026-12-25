package com.divinelink.core.network.di

import com.divinelink.core.network.account.service.AccountService
import com.divinelink.core.network.account.service.ProdAccountService
import com.divinelink.core.network.app.AppInfoService
import com.divinelink.core.network.app.ProdAppInfoService
import com.divinelink.core.network.awards.AwardsService
import com.divinelink.core.network.awards.ProdAwardsService
import com.divinelink.core.network.client.AuthTMDbClient
import com.divinelink.core.network.client.OMDbClient
import com.divinelink.core.network.client.PersistentCookieStorage
import com.divinelink.core.network.client.RestClient
import com.divinelink.core.network.client.SeerrClient
import com.divinelink.core.network.client.TMDbClient
import com.divinelink.core.network.client.TraktClient
import com.divinelink.core.network.client.ktorClient
import com.divinelink.core.network.details.person.service.PersonService
import com.divinelink.core.network.details.person.service.ProdPersonService
import com.divinelink.core.network.jellyseerr.service.ProdSeerrService
import com.divinelink.core.network.jellyseerr.service.SeerrService
import com.divinelink.core.network.list.service.ListService
import com.divinelink.core.network.list.service.ProdListService
import com.divinelink.core.network.network.NetworkService
import com.divinelink.core.network.network.ProdNetworkService
import com.divinelink.core.network.omdb.service.OMDbService
import com.divinelink.core.network.omdb.service.ProdOMDbService
import com.divinelink.core.network.opendata.OpenDataService
import com.divinelink.core.network.opendata.ProdOpenDataService
import com.divinelink.core.network.trakt.service.ProdTraktService
import com.divinelink.core.network.trakt.service.TraktService
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val proxyEngine = named("ktor.engine.proxy")

val remoteModule = module {

  single<HttpClient> {
    ktorClient(
      engine = get(),
      config = get(),
    )
  }
  single<TMDbClient> {
    TMDbClient(
      engine = get(proxyEngine),
      secret = get(),
      config = get(),
      scope = get(),
      storage = get(),
    )
  }
  single<AuthTMDbClient> {
    AuthTMDbClient(
      engine = get(proxyEngine),
      encryptedStorage = get(),
      secret = get(),
      config = get(),
      scope = get(),
      storage = get(),
    )
  }
  singleOf(::RestClient) { bind<RestClient>() }
  singleOf(::SeerrClient) { bind<SeerrClient>() }
  singleOf(::OMDbClient) { bind<OMDbClient>() }
  singleOf(::TraktClient) { bind<TraktClient>() }
  singleOf(::ProdAccountService) { bind<AccountService>() }
  singleOf(::ProdListService) { bind<ListService>() }
  singleOf(::ProdSeerrService) { bind<SeerrService>() }
  singleOf(::ProdPersonService) { bind<PersonService>() }
  singleOf(::ProdOMDbService) { bind<OMDbService>() }
  singleOf(::ProdTraktService) { bind<TraktService>() }
  singleOf(::ProdAppInfoService) { bind<AppInfoService>() }
  singleOf(::ProdAwardsService) { bind<AwardsService>() }
  singleOf(::ProdOpenDataService) { bind<OpenDataService>() }
  singleOf(::ProdNetworkService) { bind<NetworkService>() }

  singleOf(::PersistentCookieStorage) { bind<PersistentCookieStorage>() }
}
