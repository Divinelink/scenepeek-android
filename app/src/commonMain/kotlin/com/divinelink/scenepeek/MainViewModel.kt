package com.divinelink.scenepeek

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.divinelink.core.commons.DeepLinkUri
import com.divinelink.core.commons.provider.ClockProvider
import com.divinelink.core.data.app.AppInfoRepository
import com.divinelink.core.data.network.NetworkMonitor
import com.divinelink.core.data.network.NetworkPermissionManager
import com.divinelink.core.data.opendata.OpenDataRepository
import com.divinelink.core.data.preferences.PreferencesRepository
import com.divinelink.core.data.track.TrackRepository
import com.divinelink.core.domain.BackupManager
import com.divinelink.core.domain.FindByIdUseCase
import com.divinelink.core.domain.GetAccountDetailsUseCase
import com.divinelink.core.domain.LocaleManager
import com.divinelink.core.domain.jellyseerr.GetJellyseerrProfileUseCase
import com.divinelink.core.domain.onboarding.OnboardingManager
import com.divinelink.core.domain.session.CreateSessionUseCase
import com.divinelink.core.model.deeplink.DeeplinkPath
import com.divinelink.core.model.deeplink.extractRouteFromDeeplink
import com.divinelink.core.model.media.MediaItem
import com.divinelink.core.model.media.MediaReference
import com.divinelink.core.model.media.MediaType
import com.divinelink.core.model.person.Gender
import com.divinelink.core.navigation.Navigator
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.core.navigation.route.Navigation.DetailsRoute
import com.divinelink.core.navigation.route.Navigation.PersonRoute
import com.divinelink.core.ui.MainUiEvent
import com.divinelink.core.ui.MainUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class MainViewModel(
  private val createSessionUseCase: CreateSessionUseCase,
  private val findByIdUseCase: FindByIdUseCase,
  private val getJellyseerrProfileUseCase: GetJellyseerrProfileUseCase,
  private val getAccountDetailsUseCase: GetAccountDetailsUseCase,
  private val trackRepository: TrackRepository,
  val networkMonitor: NetworkMonitor,
  val onboardingManager: OnboardingManager,
  val preferencesRepository: PreferencesRepository,
  val navigator: Navigator,
  val appInfoRepository: AppInfoRepository,
  val openDataRepository: OpenDataRepository,
  val localeManager: LocaleManager,
  val backupManager: BackupManager,
  val clock: ClockProvider,
  networkPermissionManager: NetworkPermissionManager,
) : ViewModel() {

  private val _uiState: MutableStateFlow<MainUiState> = MutableStateFlow(MainUiState.Completed)
  val uiState: StateFlow<MainUiState> = _uiState

  private val _uiEvent: MutableStateFlow<MainUiEvent> = MutableStateFlow(MainUiEvent.None)
  val uiEvent: StateFlow<MainUiEvent> = _uiEvent

  init {
    refreshJellyseerrSession()

    appInfoRepository.updaterOptIn
      .distinctUntilChanged()
      .onEach { enabled ->
        appInfoRepository
          .fetchLatestAppVersion(fetchRemote = enabled)
          .launchIn(viewModelScope)
      }
      .launchIn(viewModelScope)

    viewModelScope.launch {
      appInfoRepository.fetchRemoteConfig()
    }

    preferencesRepository
      .themePreferences
      .map { it.appLanguage }
      .distinctUntilChanged()
      .filter { it != localeManager.currentLanguageTag() }
      .onEach { localeManager.apply(it) }
      .launchIn(viewModelScope)

    appInfoRepository
      .backupInfo
      .distinctUntilChanged()
      .onEach { backupInfo ->
        if (backupInfo.eligibleForAutoBackups(clock)) {
          backupInfo.pathBackup?.let { path -> handleAutomaticBackup(path) }
        }
      }
      .launchIn(viewModelScope)

    networkPermissionManager
      .isLocalNetworkAccessRequired
      .onEach { askPermission ->
        if (askPermission) {
          updateUiEvent(MainUiEvent.Navigate(Navigation.LocalNetworkAccessRoute))
        }
      }
      .launchIn(viewModelScope)

    viewModelScope.launch {
      getAccountDetailsUseCase
        .invoke(true)
        .collect()
    }
  }

  private fun updateUiEvent(event: MainUiEvent) {
    _uiEvent.value = event
  }

  fun consumeUiEvent() {
    _uiEvent.value = MainUiEvent.None
  }

  fun handleDeepLink(uri: String?) {
    val deeplinkUri = DeepLinkUri.parse(uri) ?: return

    when {
      deeplinkUri.isForTMDBAuth() -> handleSchemeTMDBRedirect(
        uri = deeplinkUri,
        onAuthSuccess = {
          viewModelScope.launch {
            createSessionUseCase.invoke(Unit)
          }
        },
      )
      deeplinkUri.isDeeplinkFromScenePeek() -> handleScenePeekDeeplink(deeplinkUri)
      deeplinkUri.isForIMDB() -> handleSchemeIMDB(
        uri = deeplinkUri,
        onHandleDeeplink = { imdbId ->
          viewModelScope.launch {
            findByIdUseCase
              .invoke(imdbId)
              .first()
              .fold(
                onSuccess = { mediaItem ->
                  when (mediaItem) {
                    is MediaItem.Media.Movie -> navigate(DeeplinkPath.Movie(mediaItem.id))
                    is MediaItem.Media.TV -> navigate(DeeplinkPath.TV(mediaItem.id))
                    is MediaItem.Person -> navigate(
                      DeeplinkPath.Person(
                        id = mediaItem.id,
                        knownForDepartment = mediaItem.knownForDepartment,
                        name = mediaItem.name,
                        profilePath = mediaItem.profilePath,
                        gender = mediaItem.gender.value,
                      ),
                    )
                    MediaItem.Unknown -> updateUiEvent(MainUiEvent.None)
                  }
                },
                onFailure = { updateUiEvent(MainUiEvent.None) },
              )
          }
        },
      )
      deeplinkUri.isForLetterboxd() -> handleSchemeLetterboxd(
        uri = deeplinkUri,
        onHandleDeeplink = { url ->
          viewModelScope.launch {
            openDataRepository
              .getMediaFromLetterboxd(url = url)
              .fold(
                onSuccess = { media -> handleLetterboxdSuccess(media, url) },
                onFailure = { updateUiEvent(MainUiEvent.OpenInBrowser(url)) },
              )
          }
        },
      )
      else -> handleScenePeekDeeplink(deeplinkUri)
    }
  }

  private fun refreshJellyseerrSession() {
    getJellyseerrProfileUseCase
      .invoke(true)
      .launchIn(viewModelScope)
  }

  private fun handleScenePeekDeeplink(uri: DeepLinkUri) {
    val route = uri.raw.extractRouteFromDeeplink() ?: return

    navigate(route)
  }

  private fun navigate(deeplink: DeeplinkPath) {
    val route = when (deeplink) {
      is DeeplinkPath.Collection -> Navigation.CollectionRoute(
        id = deeplink.id.toInt(),
        name = "",
        backdropPath = null,
        posterPath = "",
      )
      is DeeplinkPath.Episode -> Navigation.Episode.FullScreenRoute(
        showId = deeplink.showId,
        showTitle = "",
        seasonTitle = "",
        seasonNumber = deeplink.seasonNumber,
        episodeIndex = deeplink.episodeNumber,
      )
      is DeeplinkPath.List -> Navigation.ListDetailsRoute(
        id = deeplink.id.toInt(),
        name = "",
        backdropPath = null,
        description = "",
        public = false,
      )
      is DeeplinkPath.Person -> PersonRoute(
        id = deeplink.id,
        knownForDepartment = deeplink.knownForDepartment,
        name = deeplink.name,
        profilePath = deeplink.profilePath,
        gender = deeplink.gender ?: Gender.NOT_SET.value,
        saved = false,
      )
      is DeeplinkPath.Season -> Navigation.SeasonRoute(
        showId = deeplink.showId,
        seasonNumber = deeplink.seasonNumber,
        backdropPath = null,
        title = "",
      )
      is DeeplinkPath.Movie -> DetailsRoute(
        id = deeplink.id,
        mediaType = MediaType.MOVIE.value,
        isFavorite = false,
      )
      is DeeplinkPath.TV -> DetailsRoute(
        id = deeplink.id,
        mediaType = MediaType.TV.value,
        isFavorite = false,
      )
    }

    updateUiEvent(MainUiEvent.Navigate(route))
  }

  private fun handleLetterboxdSuccess(
    media: MediaReference,
    url: String,
  ) {
    when (media.mediaType) {
      MediaType.TV -> navigate(DeeplinkPath.TV(media.mediaId))
      MediaType.MOVIE -> navigate(DeeplinkPath.Movie(media.mediaId))
      MediaType.PERSON -> navigate(
        DeeplinkPath.Person(
          id = media.mediaId,
          knownForDepartment = null,
          name = null,
          profilePath = null,
          gender = null,
        ),
      )
      MediaType.UNKNOWN -> updateUiEvent(MainUiEvent.OpenInBrowser(url))
    }
  }

  private fun handleAutomaticBackup(path: String) = viewModelScope.launch {
    trackRepository
      .backupLibrary()
      .onSuccess { backup ->
        backupManager.silentSave(
          fileData = backup,
          path = path,
        ).fold(
          onSuccess = { saved ->
            if (saved) {
              appInfoRepository.updateLastBackup()
            }
          },
          onFailure = { appInfoRepository.setBackupError() },
        )
      }
  }
}

private fun handleSchemeIMDB(
  uri: DeepLinkUri,
  onHandleDeeplink: (String) -> Unit,
) {
  val path = uri.path ?: return

  when {
    path.startsWith("/title/") -> {
      val imdbId = path.substringAfter("/title/").substringBefore("/")
      if (imdbId.startsWith("tt")) {
        onHandleDeeplink(imdbId)
      }
    }

    path.startsWith("/name/") -> {
      val nameId = path.substringAfter("/name/").substringBefore("/")
      if (nameId.startsWith("nm")) {
        onHandleDeeplink(nameId)
      }
    }
  }
}

private fun handleSchemeTMDBRedirect(
  uri: DeepLinkUri,
  onAuthSuccess: () -> Unit,
) {
  if (
    uri.scheme == "scenepeek" &&
    uri.host == "auth" &&
    uri.path == "/redirect"
  ) {
    onAuthSuccess()
  }
}

private fun handleSchemeLetterboxd(
  uri: DeepLinkUri,
  onHandleDeeplink: (String) -> Unit,
) {
  val path = uri.raw
  onHandleDeeplink(path)
}

private fun DeepLinkUri.isForTMDBAuth(): Boolean = scheme == "scenepeek" &&
  host == "auth" &&
  path == "/redirect"

private fun DeepLinkUri.isDeeplinkFromScenePeek(): Boolean = scheme == "scenepeek" &&
  (host == "movie" || host == "tv" || host == "person" || host == "collection" || host == "list")

private fun DeepLinkUri.isForIMDB(): Boolean = scheme == "https" &&
  (host == "imdb.com" || host == "www.imdb.com" || host == "m.imdb.com")

private fun DeepLinkUri.isForLetterboxd(): Boolean = scheme == "https" &&
  (host == "letterboxd.com" || host == "www.letterboxd.com" || host == "boxd.it")
