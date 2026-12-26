package com.divinelink.feature.user.data

import com.divinelink.core.fixtures.model.account.AccountDetailsFactory
import com.divinelink.core.fixtures.model.media.MediaItemFactory
import com.divinelink.core.model.account.TMDBAccount
import com.divinelink.core.model.exception.AppException
import com.divinelink.core.model.exception.SessionException
import com.divinelink.core.model.media.MediaItem
import com.divinelink.core.model.media.MediaType
import com.divinelink.core.model.sort.SortBy
import com.divinelink.core.model.sort.SortContext
import com.divinelink.core.model.sort.SortDirection
import com.divinelink.core.model.sort.SortOption
import com.divinelink.core.model.user.data.UserDataSection
import com.divinelink.core.testing.MainDispatcherRule
import com.divinelink.core.testing.assertUiState
import com.divinelink.core.testing.expectUiStates
import com.divinelink.core.testing.factories.model.data.UserDataResponseFactory
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import kotlin.test.Test

class UserDataViewModelTest {

  private val testRobot = UserDataViewModelTestRobot()

  @get:Rule
  val mainDispatcherRule = MainDispatcherRule()

  @Test
  fun `given user is unauthenticated when view model is created then show unauthenticated error`() =
    runTest {
      testRobot
        .mockObserveAccount {
          mockResponse(Result.failure(SessionException.Unauthenticated()))
        }
        .withNavArg(
          section = UserDataSection.Watchlist,
          mediaType = MediaType.MOVIE,
        )
        .buildViewModel()
        .assertUiState(
          expectedUiState = createUiState(
            mediaType = MediaType.MOVIE,
            section = UserDataSection.Watchlist,
            form = UserDataForm.Error.Unauthenticated,
          ),
        )
    }

  @Test
  fun `test fetch user data with network error`() = runTest {
    testRobot
      .mockObserveAccount {
        mockResponse(Result.failure(AppException.Offline()))
      }
      .withNavArg(
        section = UserDataSection.Favorites,
        mediaType = MediaType.TV,
      )
      .buildViewModel()
      .assertUiState(
        expectedUiState = createUiState(
          mediaType = MediaType.TV,
          section = UserDataSection.Favorites,
          form = UserDataForm.Error.Network,
        ),
      )
  }

  @Test
  fun `given generic error when view model is created then show generic error`() = runTest {
    testRobot
      .mockObserveAccount {
        mockResponse(Result.failure(Exception()))
      }
      .withNavArg(
        section = UserDataSection.Watchlist,
        mediaType = MediaType.MOVIE,
      )
      .buildViewModel()
      .assertUiState(
        expectedUiState = createUiState(
          mediaType = MediaType.MOVIE,
          section = UserDataSection.Watchlist,
          form = UserDataForm.Error.Unknown,
        ),
      )
  }

  @Test
  fun `given user is authenticated when view model is created then fetch watchlist`() = runTest {
    testRobot
      .mockObserveAccount {
        mockResponse(Result.success(TMDBAccount.LoggedIn(AccountDetailsFactory.Pinkman())))
      }
      .mockFetchUserData {
        mockSuccess(
          flowOf(
            Result.success(UserDataResponseFactory.movies()),
          ),
        )
      }
      .withNavArg(
        section = UserDataSection.Watchlist,
        mediaType = MediaType.MOVIE,
      )
      .buildViewModel()
      .assertUiState(
        expectedUiState = createUiState(
          mediaType = MediaType.MOVIE,
          section = UserDataSection.Watchlist,
          form = UserDataForm.Data(
            mediaType = MediaType.MOVIE,
            paginationData = mapOf(
              1 to UserDataResponseFactory.movies().data,
            ),
            totalResults = UserDataResponseFactory.movies().totalResults,
          ),
          page = 2,
        ),
      )
  }

  @Test
  fun `test fetch rated tv with success`() = runTest {
    testRobot
      .mockObserveAccount {
        mockResponse(Result.success(TMDBAccount.LoggedIn(AccountDetailsFactory.Pinkman())))
      }
      .mockFetchUserData {
        mockSuccess(
          flowOf(
            Result.success(UserDataResponseFactory.tv()),
          ),
        )
      }
      .withNavArg(
        section = UserDataSection.Ratings,
        mediaType = MediaType.TV,
      )
      .buildViewModel()
      .assertUiState(
        expectedUiState = createUiState(
          mediaType = MediaType.TV,
          section = UserDataSection.Ratings,
          form = UserDataForm.Data(
            mediaType = MediaType.TV,
            paginationData = mapOf(
              1 to UserDataResponseFactory.tv().data,
            ),
            totalResults = UserDataResponseFactory.tv().totalResults,
          ),
          page = 2,
        ),
      )
  }

  @Test
  fun `test fetchWatchlist with generic error`() = runTest {
    testRobot
      .mockObserveAccount {
        mockResponse(Result.success(TMDBAccount.LoggedIn(AccountDetailsFactory.Pinkman())))
      }
      .withNavArg(
        section = UserDataSection.Watchlist,
        mediaType = MediaType.MOVIE,
      )
      .buildViewModel()
      .assertUiState(
        expectedUiState = createUiState(
          mediaType = MediaType.MOVIE,
          section = UserDataSection.Watchlist,
          form = UserDataForm.Error.Unknown,
        ),
      )
  }

  @Test
  fun `test onLoadMore`() = runTest {
    testRobot
      .mockObserveAccount {
        mockResponse(Result.success(TMDBAccount.LoggedIn(AccountDetailsFactory.Pinkman())))
      }
      .mockFetchUserData { mockSuccess(Result.success(UserDataResponseFactory.movies())) }
      .withNavArg(
        section = UserDataSection.Watchlist,
        mediaType = MediaType.MOVIE,
      )
      .buildViewModel()
      .expectUiStates(
        action = {
          mockFetchUserData {
            mockSuccess(
              Result.success(
                UserDataResponseFactory.movies(
                  page = 2,
                  canFetchMore = false,
                ),
              ),
            )
          }
          onLoadMore()
        },
        uiStates = listOf(
          createUiState(
            mediaType = MediaType.MOVIE,
            section = UserDataSection.Watchlist,
            form = UserDataForm.Data(
              mediaType = MediaType.MOVIE,
              paginationData = mapOf(
                1 to UserDataResponseFactory.movies().data,
              ),
              totalResults = UserDataResponseFactory.movies().totalResults,
            ),
            page = 2,
          ),
          createUiState(
            mediaType = MediaType.MOVIE,
            section = UserDataSection.Watchlist,
            form = UserDataForm.Data(
              mediaType = MediaType.MOVIE,
              paginationData = mapOf(
                1 to UserDataResponseFactory.movies().data,
                2 to UserDataResponseFactory.movies(2).data,
              ),
              totalResults = UserDataResponseFactory.movies().totalResults,
            ),
            page = 3,
            canFetchMore = false,
          ),
        ),
      )
  }

  @Test
  fun `test onRefresh when state is unknown error for movie`() = runTest {
    testRobot
      .mockObserveAccount {
        mockResponse(Result.failure(Exception()))
      }
      .withNavArg(
        section = UserDataSection.Watchlist,
        mediaType = MediaType.MOVIE,
      )
      .buildViewModel()
      .assertUiState(
        expectedUiState = createUiState(
          mediaType = MediaType.MOVIE,
          section = UserDataSection.Watchlist,
          form = UserDataForm.Error.Unknown,
        ),
      )
      .mockFetchUserData {
        mockSuccess(
          flowOf(Result.success(UserDataResponseFactory.movies())),
        )
      }
      .onRefresh()
      .assertUiState(
        expectedUiState = createUiState(
          mediaType = MediaType.MOVIE,
          section = UserDataSection.Watchlist,
          form = UserDataForm.Data(
            mediaType = MediaType.MOVIE,
            paginationData = mapOf(
              1 to UserDataResponseFactory.movies().data,
            ),
            totalResults = UserDataResponseFactory.movies().totalResults,
          ),
          page = 2,
        ),
      )
  }

  @Test
  fun `test onRefresh when state is unknown error for tv`() = runTest {
    testRobot
      .mockObserveAccount {
        mockResponse(Result.failure(Exception()))
      }
      .withNavArg(
        section = UserDataSection.Watchlist,
        mediaType = MediaType.MOVIE,
      )
      .buildViewModel()
      .assertUiState(
        expectedUiState = createUiState(
          mediaType = MediaType.MOVIE,
          section = UserDataSection.Watchlist,
          form = UserDataForm.Error.Unknown,
        ),
      )
      .mockFetchUserData {
        mockSuccess(
          flowOf(Result.success(UserDataResponseFactory.tv())),
        )
      }
      .onRefresh()
      .assertUiState(
        expectedUiState = createUiState(
          mediaType = MediaType.MOVIE,
          section = UserDataSection.Watchlist,
          form = UserDataForm.Data(
            mediaType = MediaType.TV,
            paginationData = mapOf(
              1 to UserDataResponseFactory.tv().data,
            ),
            totalResults = UserDataResponseFactory.tv().totalResults,
          ),
          page = 2,
        ),
      )
  }

  @Test
  fun `test switch sort direction completely refreshes data`() = runTest {
    testRobot
      .mockObserveAccount {
        mockResponse(Result.success(TMDBAccount.LoggedIn(AccountDetailsFactory.Pinkman())))
      }
      .mockFetchUserData { mockSuccess(Result.success(UserDataResponseFactory.movies())) }
      .withNavArg(
        section = UserDataSection.Watchlist,
        mediaType = MediaType.MOVIE,
      )
      .buildViewModel()
      .expectUiStates(
        action = {
          mockFetchUserData {
            mockSuccess(
              Result.success(
                UserDataResponseFactory.movies(
                  page = 2,
                  canFetchMore = false,
                ),
              ),
            )
          }
          onLoadMore()
        },
        uiStates = listOf(
          createUiState(
            mediaType = MediaType.MOVIE,
            section = UserDataSection.Watchlist,
            form = UserDataForm.Data(
              mediaType = MediaType.MOVIE,
              paginationData = mapOf(
                1 to UserDataResponseFactory.movies().data,
              ),
              totalResults = UserDataResponseFactory.movies().totalResults,
            ),
            page = 2,
          ),
          createUiState(
            mediaType = MediaType.MOVIE,
            section = UserDataSection.Watchlist,
            form = UserDataForm.Data(
              mediaType = MediaType.MOVIE,
              paginationData = mapOf(
                1 to UserDataResponseFactory.movies().data,
                2 to UserDataResponseFactory.movies(2).data,
              ),
              totalResults = UserDataResponseFactory.movies().totalResults,
            ),
            page = 3,
            canFetchMore = false,
          ),
        ),
      )
      .mockFetchUserData {
        mockSuccess(
          Result.success(
            UserDataResponseFactory.movies(
              page = 1,
              canFetchMore = true,
            ).copy(
              data = MediaItemFactory.movies(),
              totalResults = MediaItemFactory.movies().size,
            ),
          ),
        )
      }
      .switchSortDirection()
      .assertUiState(
        createUiState(
          mediaType = MediaType.MOVIE,
          section = UserDataSection.Watchlist,
          form = UserDataForm.Data(
            mediaType = MediaType.MOVIE,
            paginationData = mapOf(
              1 to MediaItemFactory.movies(),
            ),
            totalResults = MediaItemFactory.movies().size,
          ),
          page = 2,
          canFetchMore = true,
          sortOption = SortOption(
            sortBy = SortBy.CreatedAt,
            direction = SortDirection.ASC,
          ),
        ),
      )
  }

  private fun createUiState(
    mediaType: MediaType,
    page: Int = 1,
    form: UserDataForm<MediaItem.Media> = UserDataForm.Loading,
    canFetchMore: Boolean = true,
    section: UserDataSection,
    sortOption: SortOption = SortOption.default(SortContext.UserData),
  ): UserDataUiState = UserDataUiState(
    mediaType = mediaType,
    page = page,
    form = form,
    canFetchMore = canFetchMore,
    section = section,
    sortOption = sortOption,
  )
}
