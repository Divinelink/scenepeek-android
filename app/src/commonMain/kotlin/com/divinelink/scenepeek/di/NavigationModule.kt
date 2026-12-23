package com.divinelink.scenepeek.di

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.divinelink.core.model.filter.MediaRequestFilter
import com.divinelink.core.model.media.decodeToMediaItem
import com.divinelink.core.model.onboarding.IntroType
import com.divinelink.core.navigation.Navigator
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.core.navigation.route.Navigation.AccountSettingsRoute
import com.divinelink.core.navigation.route.Navigation.AppearanceSettingsRoute
import com.divinelink.core.navigation.route.Navigation.JellyseerrSettingsRoute
import com.divinelink.core.scaffold.LocalScenePeekAppState
import com.divinelink.core.ui.TestTags
import com.divinelink.feature.add.to.account.list.ui.AddToListScreen
import com.divinelink.feature.add.to.account.modal.ActionMenuEntryPoint
import com.divinelink.feature.add.to.account.modal.ActionMenuModal
import com.divinelink.feature.awards.category.ui.AwardCategoryScreen
import com.divinelink.feature.awards.detail.ui.AwardDetailsScreen
import com.divinelink.feature.awards.popular.ui.AwardsScreen
import com.divinelink.feature.collections.ui.CollectionsScreen
import com.divinelink.feature.credits.ui.CreditsScreen
import com.divinelink.feature.details.media.ui.DetailsScreen
import com.divinelink.feature.details.person.ui.PersonScreen
import com.divinelink.feature.details.poster.PosterScreen
import com.divinelink.feature.discover.ui.DiscoverScreen
import com.divinelink.feature.episode.ui.EpisodeScreen
import com.divinelink.feature.home.HomeScreen
import com.divinelink.feature.home.customize.CustomizeDashboardModal
import com.divinelink.feature.home.nextup.modal.EpisodesOverviewModal
import com.divinelink.feature.home.progress.ProgressScreen
import com.divinelink.feature.lists.create.ui.CreateListScreen
import com.divinelink.feature.lists.details.ui.ListDetailsScreen
import com.divinelink.feature.lists.user.ListsScreen
import com.divinelink.feature.media.lists.ui.MediaListsScreen
import com.divinelink.feature.onboarding.ui.IntroModalBottomSheet
import com.divinelink.feature.profile.ProfileScreen
import com.divinelink.feature.requests.ui.RequestsScreen
import com.divinelink.feature.search.ui.SearchScreen
import com.divinelink.feature.season.ui.SeasonScreen
import com.divinelink.feature.settings.app.SettingsScreen
import com.divinelink.feature.settings.app.about.AboutSettingsScreen
import com.divinelink.feature.settings.app.account.AccountSettingsScreen
import com.divinelink.feature.settings.app.account.jellyseerr.JellyseerrSettingsScreen
import com.divinelink.feature.settings.app.appearance.AppearanceSettingsScreen
import com.divinelink.feature.settings.app.backup.BackupScreen
import com.divinelink.feature.settings.app.details.DetailPreferencesSettingsScreen
import com.divinelink.feature.settings.app.links.LinkHandlingSettingsScreen
import com.divinelink.feature.settings.app.network.NetworkSettingsScreen
import com.divinelink.feature.settings.app.updates.AppUpdatesScreen
import com.divinelink.feature.settings.permission.localnetwork.ui.LocalNetworkAccessScreen
import com.divinelink.feature.tmdb.auth.TMDBAuthScreen
import com.divinelink.feature.updater.ui.UpdaterScreen
import com.divinelink.feature.user.data.UserDataScreen
import com.divinelink.feature.webview.WebViewScreen
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class, ExperimentalComposeUiApi::class)
val navigationModule = module {

  single { Navigator() }

  navigation<Navigation.HomeRoute> {
    val navigator = get<Navigator>()
    HomeScreen(
      onNavigate = navigator::navigate,
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
    )
  }

  navigation<Navigation.PersonRoute> { key ->
    val navigator = get<Navigator>()
    PersonScreen(
      route = key,
      onNavigate = navigator::navigate,
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
    )
  }

  navigation<Navigation.DetailsRoute> { key ->
    val navigator = get<Navigator>()
    DetailsScreen(
      route = key,
      onNavigate = navigator::navigate,
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
    )
  }

  navigation<Navigation.SearchRoute> {
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.SearchScreen(onNavigate = navigator::navigate)
  }

  navigation<Navigation.SettingsRoute> {
    val navigator = get<Navigator>()
    SettingsScreen(
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
      onNavigate = navigator::navigate,
    )
  }

  navigation<AccountSettingsRoute> {
    val navigator = get<Navigator>()
    AccountSettingsScreen(
      onNavigate = navigator::navigate,
      sharedTransitionScope = LocalScenePeekAppState.current.sharedTransitionScope,
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
    )
  }

  navigation<JellyseerrSettingsRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.JellyseerrSettingsScreen(
      sharedTransitionScope = LocalScenePeekAppState.current.sharedTransitionScope,
      onNavigateUp = { navigator.goBack() },
      withNavigationBar = key.withNavigationBar,
    )
  }

  navigation<AppearanceSettingsRoute> {
    val navigator = get<Navigator>()
    AppearanceSettingsScreen(
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
      onNavigateUp = { navigator.goBack() },
    )
  }

  navigation<Navigation.DetailsPreferencesSettingsRoute> {
    val navigator = get<Navigator>()
    DetailPreferencesSettingsScreen(
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
      onNavigateUp = { navigator.goBack() },
    )
  }

  navigation<Navigation.LinkHandlingSettingsRoute> {
    val navigator = get<Navigator>()
    LinkHandlingSettingsScreen(
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
      navigateUp = { navigator.goBack() },
    )
  }

  navigation<Navigation.AboutSettingsRoute> {
    val navigator = get<Navigator>()
    AboutSettingsScreen(
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.CreditsRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.CreditsScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.UserDataRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.UserDataScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.Onboarding.FullScreenRoute> {
    val navigator = get<Navigator>()
    NavigationBackHandler(
      state = rememberNavigationEventState(NavigationEventInfo.None),
      isBackEnabled = false,
      onBackCompleted = {},
    )

    IntroModalBottomSheet(
      modifier = Modifier.testTag(TestTags.Onboarding.FULLSCREEN),
      type = IntroType.Onboarding,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.Onboarding.ModalRoute>(metadata = DialogSceneStrategy.dialog()) {
    val navigator = get<Navigator>()
    NavigationBackHandler(
      state = rememberNavigationEventState(NavigationEventInfo.None),
      isBackEnabled = false,
      onBackCompleted = {},
    )

    IntroModalBottomSheet(
      modifier = Modifier.testTag(TestTags.Onboarding.MODAL),
      type = IntroType.Onboarding,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.Onboarding.Changelog>(metadata = DialogSceneStrategy.dialog()) { key ->
    val navigator = get<Navigator>()

    IntroModalBottomSheet(
      modifier = Modifier.testTag(TestTags.Onboarding.MODAL),
      type = IntroType.Changelog,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.TMDBAuthRoute> {
    val navigator = get<Navigator>()
    TMDBAuthScreen(onNavigate = navigator::navigate)
  }

  navigation<Navigation.ProfileRoute> {
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.ProfileScreen(
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.ListsRoute> {
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.ListsScreen(
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.ListDetailsRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.ListDetailsScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.CreateListRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.CreateListScreen(
      route = key,
      onNavigateUp = navigator::goBack,
      onNavigateBackToLists = {},
    )
  }

  navigation<Navigation.EditListRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.CreateListScreen(
      route = key,
      onNavigateUp = navigator::goBack,
      onNavigateBackToLists = { navigator.navigate(Navigation.ListsRoute) },
    )
  }

  navigation<Navigation.AddToListRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.AddToListScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.WebViewRoute> { key ->
    val navigator = get<Navigator>()
    WebViewScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.SeerrRequestsRoute> { key ->
    val filter = MediaRequestFilter.from(key.filterValue)

    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.RequestsScreen(
      filter = filter,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.ActionMenuRoute.Media>(DialogSceneStrategy.dialog()) { key ->
    val navigator = get<Navigator>()
    val mediaItem = key.encodedMediaItem.decodeToMediaItem()

    ActionMenuModal(
      entryPoint = ActionMenuEntryPoint.Other(mediaItem),
      onDismissRequest = navigator::goBack,
      onMultiSelect = {},
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.ActionMenuRoute.ShowProgress>(DialogSceneStrategy.dialog()) { key ->
    val navigator = get<Navigator>()

    ActionMenuModal(
      entryPoint = ActionMenuEntryPoint.ShowProgress(
        key.showId,
        key.status,
      ),
      onDismissRequest = navigator::goBack,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.Discover.Default> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.DiscoverScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.Discover.Custom> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.DiscoverScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.MediaPosterRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.PosterScreen(
      path = key.posterPath,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.MediaListsRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.MediaListsScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.SeasonRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.SeasonScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.Episode.FullScreenRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.EpisodeScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.Episode.ModalRoute>(metadata = DialogSceneStrategy.dialog()) { key ->
    val navigator = get<Navigator>()

    EpisodesOverviewModal(
      route = key,
      onDismissRequest = navigator::goBack,
    )
  }

  navigation<Navigation.CollectionRoute> { key ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.CollectionsScreen(
      route = key,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.UpdaterRoute>(metadata = DialogSceneStrategy.dialog()) {
    val navigator = get<Navigator>()
    UpdaterScreen(
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.AppUpdatesSettingsRoute> {
    val navigator = get<Navigator>()
    AppUpdatesScreen(
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.AwardsRoute> {
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.AwardsScreen(
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.AwardDetailsRoute> { route ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.AwardDetailsScreen(
      route = route,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.AwardCategoryRoute> { route ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.AwardCategoryScreen(
      route = route,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.CustomizeDashboardRoute>(DialogSceneStrategy.dialog()) {
    val navigator = get<Navigator>()
    CustomizeDashboardModal(
      onDismissRequest = navigator::goBack,
    )
  }

  navigation<Navigation.ProgressScreenRoute> { route ->
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.ProgressScreen(
      tab = route.tab,
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.BackupAndRestoreSettingsRoute> {
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.BackupScreen(
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.LocalNetworkAccessRoute> {
    val navigator = get<Navigator>()
    LocalNavAnimatedContentScope.current.LocalNetworkAccessScreen(
      onNavigate = navigator::navigate,
    )
  }

  navigation<Navigation.Settings.NetworkRoute> {
    val navigator = get<Navigator>()
    NetworkSettingsScreen(
      animatedVisibilityScope = LocalNavAnimatedContentScope.current,
      onNavigate = navigator::navigate,
    )
  }
}
