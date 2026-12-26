package com.divinelink.core.data.di

import com.divinelink.core.data.FilterRepository
import com.divinelink.core.data.account.AccountRepository
import com.divinelink.core.data.account.ProdAccountRepository
import com.divinelink.core.data.app.AppInfoRepository
import com.divinelink.core.data.app.ProdAppInfoRepository
import com.divinelink.core.data.auth.AuthRepository
import com.divinelink.core.data.auth.ProdAuthRepository
import com.divinelink.core.data.awards.AwardsRepository
import com.divinelink.core.data.awards.ProdAwardsRepository
import com.divinelink.core.data.details.repository.DetailsRepository
import com.divinelink.core.data.details.repository.ProdDetailsRepository
import com.divinelink.core.data.jellyseerr.repository.ProdSeerrRepository
import com.divinelink.core.data.jellyseerr.repository.SeerrRepository
import com.divinelink.core.data.list.ListRepository
import com.divinelink.core.data.list.ProdListRepository
import com.divinelink.core.data.media.repository.MediaRepository
import com.divinelink.core.data.media.repository.ProdMediaRepository
import com.divinelink.core.data.network.NetworkRepository
import com.divinelink.core.data.network.ProdNetworkRepository
import com.divinelink.core.data.opendata.OpenDataRepository
import com.divinelink.core.data.opendata.ProdOpenDataRepository
import com.divinelink.core.data.person.repository.PersonRepository
import com.divinelink.core.data.person.repository.ProdPersonRepository
import com.divinelink.core.data.preferences.PreferencesRepository
import com.divinelink.core.data.preferences.ProdPreferencesRepository
import com.divinelink.core.data.search.ProdSearchRepository
import com.divinelink.core.data.search.SearchRepository
import com.divinelink.core.data.session.repository.ProdSessionRepository
import com.divinelink.core.data.session.repository.RequestTokenManager
import com.divinelink.core.data.session.repository.SessionRepository
import com.divinelink.core.data.shared.UserDataRepository
import com.divinelink.core.data.tabs.ProdTabsRepository
import com.divinelink.core.data.tabs.TabsRepository
import com.divinelink.core.data.track.ProdTrackRepository
import com.divinelink.core.data.track.TrackRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val dataModule = module {

  single { RequestTokenManager }
  singleOf(::ProdAccountRepository) { bind<AccountRepository>() }
  singleOf(::ProdMediaRepository) { bind<MediaRepository>() }
  singleOf(::ProdListRepository) { bind<ListRepository>() }
  singleOf(::ProdDetailsRepository) { bind<DetailsRepository>() }
  singleOf(::ProdSessionRepository) { bind<SessionRepository>() }
  singleOf(::ProdSeerrRepository) { bind<SeerrRepository>() }
  singleOf(::ProdPersonRepository) { bind<PersonRepository>() }
  singleOf(::ProdPreferencesRepository) { bind<PreferencesRepository>() }
  singleOf(::ProdAuthRepository) { bind<AuthRepository>() }
  singleOf(::ProdAppInfoRepository) { bind<AppInfoRepository>() }
  singleOf(::ProdAwardsRepository) { bind<AwardsRepository>() }
  singleOf(::ProdSearchRepository) { bind<SearchRepository>() }
  singleOf(::ProdOpenDataRepository) { bind<OpenDataRepository>() }
  singleOf(::ProdTrackRepository) { bind<TrackRepository>() }
  singleOf(::ProdTabsRepository) { bind<TabsRepository>() }
  singleOf(::ProdNetworkRepository) { bind<NetworkRepository>() }
  singleOf(::FilterRepository)
  singleOf(::UserDataRepository)
}
