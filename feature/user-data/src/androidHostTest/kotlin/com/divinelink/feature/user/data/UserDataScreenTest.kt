package com.divinelink.feature.user.data

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import com.divinelink.core.data.shared.UserDataRepository
import com.divinelink.core.domain.components.SwitchViewButtonViewModel
import com.divinelink.core.fixtures.data.preferences.TestPreferencesRepository
import com.divinelink.core.fixtures.model.account.TMDBAccountFactory
import com.divinelink.core.model.exception.AppException
import com.divinelink.core.model.exception.SessionException
import com.divinelink.core.model.media.MediaType
import com.divinelink.core.model.media.encodeToString
import com.divinelink.core.model.sort.SortContext
import com.divinelink.core.model.sort.SortOption
import com.divinelink.core.model.tab.MediaTab
import com.divinelink.core.model.user.data.UserDataParameters
import com.divinelink.core.model.user.data.UserDataSection
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.core.testing.ComposeTest
import com.divinelink.core.testing.factories.model.data.UserDataResponseFactory
import com.divinelink.core.testing.setVisibilityScopeContent
import com.divinelink.core.testing.uiTest
import com.divinelink.core.testing.usecase.TestFetchUserDataUseCase
import com.divinelink.core.testing.usecase.TestObserveAccountUseCase
import com.divinelink.core.ui.TestTags
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.resources.core_ui_error_generic_description
import com.divinelink.core.ui.resources.core_ui_error_generic_title
import com.divinelink.core.ui.resources.core_ui_login
import com.divinelink.core.ui.resources.core_ui_not_connected
import com.divinelink.core.ui.resources.core_ui_offline_description
import com.divinelink.feature.user.data.resources.Res
import com.divinelink.feature.user.data.resources.feature_user_data_empty_watchlist
import com.divinelink.feature.user.data.resources.feature_user_data_login_watchlist_description
import com.divinelink.feature.user.data.section.UserDataSectionViewModel
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.getString
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds

class UserDataScreenTest : ComposeTest() {

  private val observeAccountUseCase = TestObserveAccountUseCase()
  private val fetchWatchlistUseCase = TestFetchUserDataUseCase()

  private val preferencesRepository = TestPreferencesRepository()
  private val userDataRepository = UserDataRepository()
  private val switchViewButtonViewModel = SwitchViewButtonViewModel(
    repository = preferencesRepository,
  )

  @BeforeTest
  override fun setUp() {
    startKoin {
      modules(
        viewModelModule,
      )
    }
  }

  @AfterTest
  fun tearDown() {
    stopKoin()
  }

  @Test
  fun `test unknown error`() = uiTest {
    val viewModelRoute = Navigation.UserDataRoute(
      mediaType = MediaType.MOVIE,
      section = UserDataSection.Watchlist,
    )
    observeAccountUseCase.mockResponse(
      Result.success(TMDBAccountFactory.loggedIn()),
    )

    setVisibilityScopeContent {
      UserDataScreen(
        route = viewModelRoute,
        onNavigate = {},
        viewModel = buildViewModel(viewModelRoute),
        switchViewButtonViewModel = switchViewButtonViewModel,
      )
    }

    waitForIdle()
    delay(2000.milliseconds)

    onNodeWithTag(TestTags.Watchlist.WATCHLIST_ERROR_CONTENT).assertIsDisplayed()
    onNodeWithTag(TestTags.BLANK_SLATE).assertIsDisplayed()
    onNodeWithText(getString(UiString.core_ui_error_generic_title)).assertIsDisplayed()
    onNodeWithText(getString(UiString.core_ui_error_generic_description)).assertIsDisplayed()
  }

  @Test
  fun `test network error`() = uiTest {
    val viewModelRoute = Navigation.UserDataRoute(
      mediaType = MediaType.MOVIE,
      section = UserDataSection.Watchlist,
    )
    observeAccountUseCase.mockResponse(response = Result.success(TMDBAccountFactory.loggedIn()))
    fetchWatchlistUseCase.mockSuccess(
      response = flowOf(Result.failure(AppException.Offline())),
    )

    setVisibilityScopeContent {
      UserDataScreen(
        route = viewModelRoute,
        onNavigate = {},
        switchViewButtonViewModel = switchViewButtonViewModel,
        viewModel = buildViewModel(viewModelRoute),
      )
    }

    onNodeWithTag(TestTags.Watchlist.WATCHLIST_ERROR_CONTENT).assertIsDisplayed()
    onNodeWithTag(TestTags.BLANK_SLATE).assertIsDisplayed()
    onNodeWithText(getString(UiString.core_ui_not_connected))
      .assertIsDisplayed()
    onNodeWithText(getString(UiString.core_ui_offline_description))
      .assertIsDisplayed()
  }

  @Test
  fun `test unauthenticated error`() = uiTest {
    val viewModelRoute = Navigation.UserDataRoute(
      mediaType = MediaType.MOVIE,
      section = UserDataSection.Watchlist,
    )
    var verifyNavigatedToTMDBLogin = false

    observeAccountUseCase.mockResponse(
      response = Result.failure(SessionException.Unauthenticated()),
    )

    setVisibilityScopeContent {
      UserDataScreen(
        route = viewModelRoute,
        onNavigate = {
          if (it is Navigation.TMDBAuthRoute) {
            verifyNavigatedToTMDBLogin = true
          }
        },
        switchViewButtonViewModel = switchViewButtonViewModel,
        viewModel = buildViewModel(viewModelRoute),
      )
    }

    val loginButton = getString(UiString.core_ui_login)

    val loginToSeeWatchlistString = getString(
      Res.string.feature_user_data_login_watchlist_description,
    )

    onNodeWithTag(TestTags.Watchlist.WATCHLIST_ERROR_CONTENT).assertIsDisplayed()
    onNodeWithText(loginToSeeWatchlistString).assertIsDisplayed()
    onNodeWithText(loginButton).assertIsDisplayed()

    // Navigate to Log in
    onNodeWithText(loginButton).performClick()
    verifyNavigatedToTMDBLogin shouldBe true
  }

  @Test
  fun `test watchlist tabs are visible with movies and tv tabs`() = uiTest {
    val viewModelRoute = Navigation.UserDataRoute(
      mediaType = MediaType.MOVIE,
      section = UserDataSection.Watchlist,
    )
    observeAccountUseCase.mockResponse(response = Result.success(TMDBAccountFactory.loggedIn()))

    setVisibilityScopeContent {
      UserDataScreen(
        route = viewModelRoute,
        onNavigate = {},
        switchViewButtonViewModel = switchViewButtonViewModel,
        viewModel = buildViewModel(viewModelRoute),
      )
    }

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.Movie.value))
      .assertIsDisplayed()
      .assertIsSelected()

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.TV.value))
      .assertIsDisplayed()
      .assertIsNotSelected()

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.TV.value))
      .performClick()
      .assertIsSelected()
  }

  @Test
  fun `test watchlist with empty content`() = uiTest {
    val viewModelRoute = Navigation.UserDataRoute(
      mediaType = MediaType.MOVIE,
      section = UserDataSection.Watchlist,
    )
    observeAccountUseCase.mockResponse(response = Result.success(TMDBAccountFactory.loggedIn()))
    fetchWatchlistUseCase.mockSuccess(
      response = flowOf(
        Result.success(UserDataResponseFactory.emptyMovies()),
        Result.success(UserDataResponseFactory.emptyTV()),
      ),
    )

    setVisibilityScopeContent {
      UserDataScreen(
        route = viewModelRoute,
        onNavigate = {},
        switchViewButtonViewModel = switchViewButtonViewModel,
        viewModel = buildViewModel(viewModelRoute),
      )
    }

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.Movie.value))
      .assertIsDisplayed()
      .assertIsSelected()

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.TV.value))
      .assertIsDisplayed()
      .assertIsNotSelected()

    onNodeWithText("Your watchlist is empty").assertIsDisplayed()

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.TV.value))
      .performClick()

    onNodeWithText("Your watchlist is empty").assertIsDisplayed()
  }

  @Test
  fun `test switch between watchlist tabs`() = uiTest {
    val viewModelRoute = Navigation.UserDataRoute(
      mediaType = MediaType.MOVIE,
      section = UserDataSection.Watchlist,
    )
    observeAccountUseCase.mockResponse(response = Result.success(TMDBAccountFactory.loggedIn()))
    fetchWatchlistUseCase.mockSuccess(
      request = UserDataParameters(
        page = 1,
        sortOption = SortOption.default(SortContext.UserData),
        mediaType = MediaType.MOVIE,
        section = UserDataSection.Watchlist,
      ),
      response = Result.success(UserDataResponseFactory.movies()),
    )

    fetchWatchlistUseCase.mockSuccess(
      request = UserDataParameters(
        page = 1,
        sortOption = SortOption.default(SortContext.UserData),
        mediaType = MediaType.TV,
        section = UserDataSection.Watchlist,
      ),
      response = Result.success(UserDataResponseFactory.emptyTV()),
    )

    setVisibilityScopeContent {
      UserDataScreen(
        route = viewModelRoute,
        onNavigate = {},
        viewModel = buildViewModel(viewModelRoute),
        switchViewButtonViewModel = switchViewButtonViewModel,
      )
    }

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.Movie.value))
      .assertIsDisplayed()
      .assertIsSelected()

    onNodeWithText("Movies").assertIsDisplayed()
    onNodeWithText("(30)").assertIsDisplayed()

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.TV.value))
      .assertIsDisplayed()
      .assertIsNotSelected()

    val emptyWatchlist = getString(
      Res.string.feature_user_data_empty_watchlist,
    )

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.TV.value))
      .performClick()

    onNodeWithText(emptyWatchlist).assertIsDisplayed()
  }

  @Test
  fun `test watchlist with movies and tv content`() = uiTest {
    val viewModelRoute = Navigation.UserDataRoute(
      mediaType = MediaType.MOVIE,
      section = UserDataSection.Watchlist,
    )
    observeAccountUseCase.mockResponse(response = Result.success(TMDBAccountFactory.loggedIn()))
    fetchWatchlistUseCase.mockSuccess(
      response = flowOf(
        Result.success(UserDataResponseFactory.movies()),
      ),
    )

    setVisibilityScopeContent {
      UserDataScreen(
        route = viewModelRoute,
        onNavigate = {},
        switchViewButtonViewModel = switchViewButtonViewModel,
        viewModel = buildViewModel(viewModelRoute),
      )
    }

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.Movie.value))
      .assertIsDisplayed()
      .assertIsSelected()

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.TV.value))
      .assertIsDisplayed()
      .assertIsNotSelected()

    val movieList = UserDataResponseFactory.movies().data

    onNodeWithText(movieList.first().name).assertIsDisplayed()
    onNodeWithText(movieList.last().name).assertDoesNotExist()

    // Scroll to the end of the list
    onNodeWithTag(TestTags.Components.MEDIA_LIST_CONTENT)
      .performScrollToNode(
        matcher = hasText(text = movieList.last().name),
      )

    onNodeWithText(movieList.last().name).assertIsDisplayed()
    onNodeWithTag(TestTags.SCROLL_TO_TOP_BUTTON).assertIsNotDisplayed()

    // Scroll up to display the ScrollToTopButton
    onNodeWithTag(TestTags.Components.MEDIA_LIST_CONTENT)
      .performTouchInput {
        val center = centerY

        swipeDown(
          startY = center,
          endY = center + 100,
        )
      }

    onNodeWithTag(TestTags.SCROLL_TO_TOP_BUTTON).assertIsDisplayed().performClick()

    // Should be at the top of the list
    onNodeWithText(movieList.first().name).assertIsDisplayed()
    onNodeWithText(movieList.last().name).assertDoesNotExist()
  }

  @Test
  fun `test navigate to details from tv content`() = uiTest {
    val viewModelRoute = Navigation.UserDataRoute(
      mediaType = MediaType.MOVIE,
      section = UserDataSection.Watchlist,
    )
    var verifyNavigatedToMediaDetails = false
    var navArgs: Navigation.DetailsRoute? = null

    observeAccountUseCase.mockResponse(response = Result.success(TMDBAccountFactory.loggedIn()))
    fetchWatchlistUseCase.mockSuccess(
      response = flowOf(
        Result.success(UserDataResponseFactory.movies()),
        Result.success(UserDataResponseFactory.tv()),
      ),
    )

    setVisibilityScopeContent {
      UserDataScreen(
        route = viewModelRoute,
        onNavigate = {
          if (it is Navigation.DetailsRoute) {
            verifyNavigatedToMediaDetails = true
            navArgs = it
          }
        },
        switchViewButtonViewModel = switchViewButtonViewModel,
        viewModel = buildViewModel(viewModelRoute),
      )
    }

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.Movie.value))
      .assertIsDisplayed()
      .assertIsSelected()

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.TV.value))
      .assertIsDisplayed()
      .assertIsNotSelected()
      .performClick()
      .assertIsSelected()

    val tvList = UserDataResponseFactory.tv().data

    onNodeWithText(tvList.first().name).assertIsDisplayed()
    onNodeWithText(tvList.last().name).assertDoesNotExist()

    onNodeWithText(tvList.first().name).performClick()

    verifyNavigatedToMediaDetails shouldBe true
    navArgs shouldBe Navigation.DetailsRoute(
      mediaType = MediaType.TV.value,
      id = tvList.first().id,
      isFavorite = tvList.first().saved,
    )
  }

  @Test
  fun `test open action modal on long press`() = uiTest {
    val viewModelRoute = Navigation.UserDataRoute(
      mediaType = MediaType.MOVIE,
      section = UserDataSection.Watchlist,
    )
    var route: Navigation? = null

    observeAccountUseCase.mockResponse(response = Result.success(TMDBAccountFactory.loggedIn()))
    fetchWatchlistUseCase.mockSuccess(
      response = flowOf(
        Result.success(UserDataResponseFactory.movies()),
        Result.success(UserDataResponseFactory.tv()),
      ),
    )

    setVisibilityScopeContent {
      UserDataScreen(
        route = viewModelRoute,
        onNavigate = { route = it },
        switchViewButtonViewModel = switchViewButtonViewModel,
        viewModel = buildViewModel(viewModelRoute),
      )
    }

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.Movie.value))
      .assertIsDisplayed()
      .assertIsSelected()

    onNodeWithTag(TestTags.Watchlist.TAB_BAR.format(MediaTab.TV.value))
      .assertIsDisplayed()
      .assertIsNotSelected()
      .performClick()
      .assertIsSelected()

    val tvList = UserDataResponseFactory.tv().data

    onNodeWithText(tvList.first().name).assertIsDisplayed()
    onNodeWithText(tvList.last().name).assertDoesNotExist()

    onNodeWithText(tvList.first().name).performTouchInput { longClick() }

    route shouldBe Navigation.ActionMenuRoute.Media(tvList.first().encodeToString())
  }

  private fun buildViewModel(route: Navigation.UserDataRoute) = UserDataSectionViewModel(
    route = route,
    userDataRepository = userDataRepository,
  )

  private val viewModelModule = module {
    viewModel { params ->
      UserDataViewModel(
        preferencesRepository = preferencesRepository,
        observeAccountUseCase = observeAccountUseCase.mock,
        fetchUserDataUseCase = fetchWatchlistUseCase.mock,
        userDataRepository = userDataRepository,
        route = params.get(),
      )
    }
  }
}
