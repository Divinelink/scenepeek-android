package com.divinelink.feature.details

import androidx.compose.material3.SnackbarResult
import com.divinelink.core.fixtures.details.media.DetailsDataFactory
import com.divinelink.core.fixtures.details.media.DetailsFormFactory
import com.divinelink.core.fixtures.details.media.DetailsFormFactory.toMovieWzd
import com.divinelink.core.fixtures.details.media.DetailsFormFactory.toTvWzd
import com.divinelink.core.fixtures.details.season.SeasonFactory
import com.divinelink.core.fixtures.model.account.AccountMediaDetailsFactory
import com.divinelink.core.fixtures.model.account.AccountMediaDetailsFactory.toWizard
import com.divinelink.core.fixtures.model.details.MediaDetailsFactory
import com.divinelink.core.fixtures.model.details.provider.WatchProvidersFactory
import com.divinelink.core.fixtures.model.details.rating.RatingCountFactory
import com.divinelink.core.fixtures.model.details.rating.RatingDetailsFactory
import com.divinelink.core.fixtures.model.details.video.VideoFactory
import com.divinelink.core.fixtures.model.jellyseerr.media.JellyseerrMediaInfoFactory
import com.divinelink.core.fixtures.model.jellyseerr.request.JellyseerrMediaRequestResponseFactory
import com.divinelink.core.fixtures.model.media.MediaItemFactory
import com.divinelink.core.fixtures.model.media.MediaItemFactory.toWizard
import com.divinelink.core.model.LCEState
import com.divinelink.core.model.UIText
import com.divinelink.core.model.account.AccountMediaDetails
import com.divinelink.core.model.details.AccountDataSection
import com.divinelink.core.model.details.DetailActionItem
import com.divinelink.core.model.details.ExternalIds
import com.divinelink.core.model.details.MediaDetails
import com.divinelink.core.model.details.SeasonProgress
import com.divinelink.core.model.details.media.DetailsForms
import com.divinelink.core.model.details.media.MediaDetailsResult
import com.divinelink.core.model.details.provider.WatchProviders
import com.divinelink.core.model.details.rating.RatingCount
import com.divinelink.core.model.details.rating.RatingDetails
import com.divinelink.core.model.details.rating.RatingSource
import com.divinelink.core.model.details.video.Video
import com.divinelink.core.model.exception.AppException
import com.divinelink.core.model.exception.SessionException
import com.divinelink.core.model.jellyseerr.media.JellyseerrMediaInfo
import com.divinelink.core.model.jellyseerr.permission.ProfilePermission
import com.divinelink.core.model.media.MediaType
import com.divinelink.core.model.tab.MovieTab
import com.divinelink.core.model.tab.Tab
import com.divinelink.core.model.tab.TvTab
import com.divinelink.core.model.track.UserShowStatus
import com.divinelink.core.testing.MainDispatcherRule
import com.divinelink.core.testing.expectUiStates
import com.divinelink.core.testing.factories.details.credits.AggregatedCreditsFactory
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.resources.core_ui_error_retry
import com.divinelink.core.ui.snackbar.SnackbarMessage
import com.divinelink.feature.details.media.ui.DetailsViewModel
import com.divinelink.feature.details.media.ui.DetailsViewState
import com.divinelink.feature.details.resources.details__added_to_watchlist
import com.divinelink.feature.details.resources.details__must_be_logged_in_to_watchlist
import com.divinelink.feature.details.resources.details__removed_from_watchlist
import com.divinelink.feature.details.resources.feature_details_jellyseerr_failed_request_delete
import com.divinelink.feature.details.resources.feature_details_jellyseerr_failure_media_delete
import com.divinelink.feature.details.resources.feature_details_jellyseerr_success_media_delete
import com.divinelink.feature.details.resources.feature_details_jellyseerr_success_request_delete
import com.divinelink.feature.details.resources.login
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import kotlin.test.Test
import com.divinelink.feature.details.resources.Res as R

class DetailsViewModelTest {

  private val testRobot = DetailsViewModelRobot()

  @get:Rule
  val mainDispatcherRule = MainDispatcherRule()

  val mediaId = 1234L
  private val movieDetails = MediaDetailsFactory.FightClub()
  private val tvDetails = MediaDetailsFactory.TheOffice()

  private fun defaultDetails(
    result: MediaDetailsResult,
    accountDetails: AccountMediaDetails = AccountMediaDetailsFactory.NotRated(),
  ) = flowOf(
    Result.success(result),
    Result.success(MediaDetailsResult.AccountDetailsSuccess(accountDetails)),
  )

  @Test
  fun `successful initialise viewModel`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = movieDetails,
          ratingSource = RatingSource.TMDB,
        ),
      )
  }

  @Test
  fun `given success details response then I expect MovieDetails`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          isLoading = false,
          mediaDetails = movieDetails,
          ratingSource = RatingSource.TMDB,
        ),
      )
  }

  @Test
  fun `given success details response updates rating source`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.IMDB,
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          isLoading = false,
          mediaDetails = movieDetails,
          ratingSource = RatingSource.IMDB,
        ),
      )
  }

  @Test
  fun `given movie is liked when MaskAsFavorite clicked then I expect to un mark it`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails.copy(isFavorite = true),
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .mockMarkAsFavoriteUseCase(
        media = MediaItemFactory.FightClub().toWizard { withFavorite(true) },
        response = Result.success(false),
      )
      .withNavArguments(
        id = mediaId,
        mediaType = MediaType.MOVIE,
      )
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated().toWizard {
            withId(mediaId)
          },
          mediaDetails = movieDetails.copy(isFavorite = true),
        ),
      )
      .onMarkAsFavorite()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated().toWizard {
            withId(mediaId)
          },
          mediaDetails = movieDetails.copy(isFavorite = false),
        ),
      )
  }

  @Test
  fun `given movie is not favorite when MaskAsFavorite clicked then I expect to mark it`() =
    runTest {
      testRobot
        .mockFetchMediaDetails(
          response = defaultDetails(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
        )
        .mockMarkAsFavoriteUseCase(
          media = MediaItemFactory.FightClub(),
          response = Result.success(true),
        )
        .withNavArguments(
          id = mediaId,
          mediaType = MediaType.MOVIE,
        )
        .buildViewModel()
        .assertViewState(
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.NotRated(),
            mediaDetails = movieDetails.copy(isFavorite = false),
          ),
        )
        .onMarkAsFavorite()
        .assertViewState(
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.NotRated(),
            mediaDetails = movieDetails.copy(isFavorite = true),
          ),
        )
    }

  @Test
  fun `given success details and movies response then I expect combined flows`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(
            MediaDetailsResult.VideosSuccess(
              VideoFactory.Youtube(),
            ),
          ),
          Result.success(
            MediaDetailsResult.AccountDetailsSuccess(
              AccountMediaDetailsFactory.NotRated(),
            ),
          ),
        ),
      )
      .withNavArguments(
        id = mediaId,
        mediaType = MediaType.MOVIE,
      )
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = movieDetails,
          trailer = VideoFactory.Youtube(),
        ),
      )
  }

  @Test
  fun `given account media details with rated I expect user rating`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(
            MediaDetailsResult.AccountDetailsSuccess(
              AccountMediaDetailsFactory.Rated(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          mediaDetails = movieDetails,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.Rated(),
        ),
      )
  }

  @Test
  fun `given non rated media I expect no user rating`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          mediaDetails = movieDetails,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
        ),
      )
  }

  @Test
  fun `given success submit rate, when I submit rate, then I expect success message`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onSetRatingState(true, null)
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          mediaDetails = movieDetails,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.Rated().toWizard {
            withRating(null)
          },
          accountDataState = mapOf(
            AccountDataSection.Watchlist to false,
            AccountDataSection.Rating to true,
            AccountDataSection.Favorite to false,
          ),
        ),
      )
      .onSetRatingState(false, 5.0f)
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          mediaDetails = movieDetails,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.Rated().toWizard {
            withRating(5.0f)
          },
          accountDataState = mapOf(
            AccountDataSection.Watchlist to false,
            AccountDataSection.Rating to false,
            AccountDataSection.Favorite to false,
          ),
        ),
      )
      // Delete rating
      .onSetRatingState(false, null)
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onSetRatingState(true, null)
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          mediaDetails = movieDetails,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.Rated().toWizard {
            withRating(null)
          },
          accountDataState = mapOf(
            AccountDataSection.Watchlist to false,
            AccountDataSection.Rating to true,
            AccountDataSection.Favorite to false,
          ),
        ),
      )
      .onSetRatingState(false, null)
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          mediaDetails = movieDetails,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.Rated().toWizard {
            withRating(null)
          },
          accountDataState = mapOf(
            AccountDataSection.Watchlist to false,
            AccountDataSection.Rating to false,
            AccountDataSection.Favorite to false,
          ),
        ),
      )
  }

  @Test
  fun `given navigation to login, when I consume it, then I expect navigation to be null`() {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onNavigateToLogin(SnackbarResult.ActionPerformed)
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = movieDetails,
          navigateToLogin = true,
        ),
      )
      .consumeNavigation()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = movieDetails,
          navigateToLogin = null,
        ),
      )
  }

  @Test
  fun `given invalid accountId when I add to watchlist I expect error`() = runTest {
    lateinit var viewModel: DetailsViewModel

    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .mockAddToWatchlist(
        response = Result.failure(SessionException.Unauthenticated()),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel().also {
        viewModel = it.getViewModel()
      }
      .expectUiStates(
        action = { onAddToWatchlist() },
        uiStates = listOf(
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            mediaDetails = movieDetails,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.NotRated(),
            snackbarMessage = null,
          ),
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            mediaDetails = movieDetails,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.NotRated(),
            snackbarMessage = null,
            accountDataState = mapOf(
              AccountDataSection.Watchlist to true,
              AccountDataSection.Rating to false,
              AccountDataSection.Favorite to false,
            ),
          ),
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            mediaDetails = movieDetails,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.NotRated(),
            snackbarMessage = SnackbarMessage.from(
              text = UIText.ResourceText(R.string.details__must_be_logged_in_to_watchlist),
              actionLabelText = UIText.ResourceText(R.string.login),
              onSnackbarResult = viewModel::navigateToLogin,
            ),
          ),
        ),
      )
  }

  @Test
  fun `given error when I add to watchlist I expect general error`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .mockAddToWatchlist(response = Result.failure(Exception()))
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onAddToWatchlist()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          mediaDetails = movieDetails,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          snackbarMessage = SnackbarMessage.from(
            text = UIText.ResourceText(UiString.core_ui_error_retry),
          ),
        ),
      )
  }

  @Test
  fun `given item on watchlist when I add to watchlist I expect removed message`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          result = MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
          accountDetails = AccountMediaDetailsFactory.Rated().toWizard { withWatchlist(true) },
        ),
      )
      .mockAddToWatchlist(Result.success(Unit))
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          mediaDetails = movieDetails,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.Rated().toWizard { withWatchlist(true) },
        ),
      )
      .expectUiStates(
        action = { onAddToWatchlist() },
        uiStates = listOf(
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            mediaDetails = movieDetails,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.Rated().toWizard { withWatchlist(true) },
            snackbarMessage = null,
          ),
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            mediaDetails = movieDetails,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.Rated().toWizard { withWatchlist(true) },
            snackbarMessage = null,
            accountDataState = mapOf(
              AccountDataSection.Watchlist to true,
              AccountDataSection.Rating to false,
              AccountDataSection.Favorite to false,
            ),
          ),
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            mediaDetails = movieDetails,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.Rated().toWizard { withWatchlist(false) },
            snackbarMessage = SnackbarMessage.from(
              text = UIText.ResourceText(
                R.string.details__removed_from_watchlist,
                movieDetails.title,
              ),
            ),
          ),
        ),
      )
  }

  @Test
  fun `given item not on watchlist when I add to watchlist I expect added message`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          result = MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
          accountDetails = AccountMediaDetailsFactory.Rated().toWizard { withWatchlist(false) },
        ),
      )
      .mockAddToWatchlist(Result.success(Unit))
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          mediaDetails = movieDetails,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.Rated().toWizard { withWatchlist(false) },
        ),
      )
      .onAddToWatchlist()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          mediaDetails = movieDetails,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.Rated().toWizard { withWatchlist(true) },
          snackbarMessage = SnackbarMessage.from(
            text = UIText.ResourceText(
              R.string.details__added_to_watchlist,
              movieDetails.title,
            ),
          ),
        ),
      )
  }

  @Test
  fun `test on CreditsSuccess MediaDetailsResult update tvCredits`() = runTest {
    val credits = AggregatedCreditsFactory.credits()
    testRobot
      .mockGetSeasonProgress(response = flowOf(emptyList()))
      .mockGetUserShowStatus(response = flowOf(null))
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(MediaDetailsResult.DetailsSuccess(tvDetails, RatingSource.TMDB)),
          Result.success(MediaDetailsResult.CreditsSuccess(credits)),
        ),
      )
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasons())
            withCast(DetailsDataFactory.Tv.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = tvDetails,
        ),
      )
  }

  @Test
  fun `test on JellyseerrDetailsSuccess movie MediaDetailsResult updates media status`() = runTest {
    testRobot
      .mockPermissions(ProfilePermission.entries)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(MediaDetailsResult.DetailsSuccess(movieDetails, RatingSource.TMDB)),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultItems)),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Movie.pending(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.pending(),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.ManageMovie,
          ),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = movieDetails,
          permissions = ProfilePermission.entries,
        ),
      )
  }

  @Test
  fun `test on JellyseerrDetailsSuccess tv MediaDetailsResult update seasons status`() = runTest {
    testRobot
      .mockGetSeasonProgress(response = flowOf(emptyList()))
      .mockGetUserShowStatus(response = flowOf(null))
      .mockPermissions(ProfilePermission.entries)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(MediaDetailsResult.DetailsSuccess(tvDetails, RatingSource.TMDB)),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultTvItems)),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Tv.available(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasonsWithStatus())
          },
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.available(),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.allWithStatus().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.ManageTvShow,
            DetailActionItem.Request,
            DetailActionItem.CreateIssue,
          ),
          permissions = ProfilePermission.entries,
        ),
      )
  }

  @Test
  fun `test on JellyseerrDetailsSuccess MediaDetailsResult updates current seasons`() = runTest {
    val channel = Channel<Result<MediaDetailsResult>>()
    testRobot
      .mockGetSeasonProgress(response = flowOf(emptyList()))
      .mockGetUserShowStatus(response = flowOf(null))
      .mockFetchMediaDetails(channel)
      .mockPermissions(ProfilePermission.entries)
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .expectUiStates(
        action = {
          launch {
            channel.send(
              Result.success(MediaDetailsResult.DetailsSuccess(tvDetails, RatingSource.TMDB)),
            )
          }

          launch {
            channel.send(
              Result.success(
                MediaDetailsResult.JellyseerrDetails.Requested(
                  JellyseerrMediaInfoFactory.Tv.available(),
                ),
              ),
            )
          }
        },
        uiStates = listOf(
          createUiState(
            mediaType = MediaType.TV,
            tabs = TvTab.entries,
            forms = DetailsFormFactory.Tv.loading(mediaId),
            jellyseerrMediaInfo = null,
            mediaId = mediaId,
            isLoading = true,
            permissions = ProfilePermission.entries,
          ),
          createUiState(
            mediaType = MediaType.TV,
            tabs = TvTab.entries,
            forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
              withAbout(DetailsDataFactory.Tv.about())
              withSeasons(DetailsDataFactory.Tv.seasons())
            },
            jellyseerrMediaInfo = null,
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = tvDetails,
            permissions = ProfilePermission.entries,
          ),
          createUiState(
            mediaType = MediaType.TV,
            tabs = TvTab.entries,
            forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
              withAbout(DetailsDataFactory.Tv.about())
              withSeasons(DetailsDataFactory.Tv.seasonsWithStatus())
            },
            jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.available(),
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = tvDetails.copy(
              seasons = SeasonFactory.allWithStatus().filterNot { it.seasonNumber == 0 },
            ),
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.AddShow,
              DetailActionItem.ManageTvShow,
              DetailActionItem.Request,
              DetailActionItem.CreateIssue,
            ),
            permissions = ProfilePermission.entries,
          ),
        ),
      )
  }

  @Test
  fun `test update media info for movie`() = runTest {
    testRobot
      .mockPermissions(ProfilePermission.entries)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultItems)),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onUpdateMediaInfo(
        JellyseerrMediaRequestResponseFactory.movie().copy(
          message = "Success",
        ).mediaInfo,
      )
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.ManageMovie,
            DetailActionItem.CreateIssue,
          ),
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.available(),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = movieDetails,
          permissions = ProfilePermission.entries,
        ),
      )
  }

  @Test
  fun `test update media info for tv with success updates current seasons`() = runTest {
    testRobot
      .mockGetSeasonProgress(response = flowOf(emptyList()))
      .mockGetUserShowStatus(response = flowOf(null))
      .mockPermissions(ProfilePermission.entries)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = tvDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(
            MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultTvItems),
          ),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Tv.partiallyAvailable(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(
              DetailsDataFactory.Tv.seasonsPartiallyAvailable(),
            )
          },
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.partiallyAvailable(),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.partiallyAvailable().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.ManageTvShow,
            DetailActionItem.Request,
            DetailActionItem.CreateIssue,
          ),
          permissions = ProfilePermission.entries,
        ),
      )
      .onUpdateMediaInfo(JellyseerrMediaRequestResponseFactory.tvAllRequested().mediaInfo)
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasonsAllRequested())
          },
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.requested(),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.allRequested().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.ManageTvShow,
            DetailActionItem.CreateIssue,
          ),
          permissions = ProfilePermission.entries,
        ),
      )
  }

  @Test
  fun `test onFetchAllRatings updates rating source`() = runTest {
    val allRatingsChannel = Channel<Result<Pair<RatingSource, RatingDetails>>>()

    testRobot
      .mockGetSeasonProgress(response = flowOf(emptyList()))
      .mockGetUserShowStatus(response = flowOf(null))
      .mockFetchMediaDetails(
        response = defaultDetails(MediaDetailsResult.DetailsSuccess(tvDetails, RatingSource.TMDB)),
      )
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasons())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = tvDetails,
          spoilersObfuscated = false,
        ),
      )
      .mockFetchAllRatingsUseCase(allRatingsChannel)
      .expectUiStates(
        action = {
          onFetchAllRatings()

          launch {
            allRatingsChannel.send(
              Result.success(RatingSource.TRAKT to RatingDetailsFactory.trakt()),
            )
          }

          launch {
            allRatingsChannel.send(
              Result.success(RatingSource.IMDB to RatingDetailsFactory.imdb()),
            )
          }
        },
        uiStates = listOf(
          createUiState(
            mediaType = MediaType.TV,
            tabs = TvTab.entries,
            forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
              withAbout(DetailsDataFactory.Tv.about())
              withSeasons(DetailsDataFactory.Tv.seasons())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.NotRated(),
            spoilersObfuscated = false,
            mediaDetails = tvDetails.copy(
              ratingCount = RatingCount(
                ratings = RatingSource.entries.associateWith { source ->
                  when (source) {
                    RatingSource.TMDB -> RatingDetails.Score(
                      voteAverage = 8.6,
                      voteCount = 4503,
                    )
                    RatingSource.IMDB -> RatingDetails.Initial
                    RatingSource.TRAKT -> RatingDetails.Initial
                    RatingSource.METACRITIC -> RatingDetails.Initial
                    RatingSource.RT -> RatingDetails.Initial
                  }
                },
              ),
            ),
          ),
          createUiState(
            mediaType = MediaType.TV,
            tabs = TvTab.entries,
            forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
              withAbout(DetailsDataFactory.Tv.about())
              withSeasons(DetailsDataFactory.Tv.seasons())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.NotRated(),
            mediaDetails = tvDetails.copy(
              ratingCount = RatingCount(
                ratings = RatingSource.entries.associateWith { source ->
                  when (source) {
                    RatingSource.TMDB -> RatingDetails.Score(
                      voteAverage = 8.6,
                      voteCount = 4503,
                    )
                    RatingSource.IMDB -> RatingDetails.Initial
                    RatingSource.TRAKT -> RatingDetailsFactory.trakt()
                    RatingSource.METACRITIC -> RatingDetails.Initial
                    RatingSource.RT -> RatingDetails.Initial
                  }
                },
              ),
            ),
            spoilersObfuscated = false,
          ),
          createUiState(
            mediaType = MediaType.TV,
            tabs = TvTab.entries,
            forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
              withAbout(DetailsDataFactory.Tv.about())
              withSeasons(DetailsDataFactory.Tv.seasons())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetailsFactory.NotRated(),
            mediaDetails = tvDetails.copy(
              ratingCount = RatingCount(
                ratings = RatingSource.entries.associateWith { source ->
                  when (source) {
                    RatingSource.TMDB -> RatingDetails.Score(
                      voteAverage = 8.6,
                      voteCount = 4503,
                    )
                    RatingSource.IMDB -> RatingDetailsFactory.imdb()
                    RatingSource.TRAKT -> RatingDetailsFactory.trakt()
                    RatingSource.METACRITIC -> RatingDetails.Initial
                    RatingSource.RT -> RatingDetails.Initial
                  }
                },
              ),
            ),
            spoilersObfuscated = false,
          ),
        ),
      )
  }

  @Test
  fun `test onMediaSourceClick for TV show emits openUrl`() = runTest {
    testRobot
      .mockGetSeasonProgress(response = flowOf(emptyList()))
      .mockGetUserShowStatus(response = flowOf(null))
      .mockFetchMediaDetails(
        response = defaultDetails(MediaDetailsResult.DetailsSuccess(tvDetails, RatingSource.TMDB)),
      )
      .withNavArguments(2316, MediaType.TV)
      .buildViewModel()
      .onMediaSourceClick(RatingSource.TMDB)
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(2316).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasons())
          },
          mediaId = 2316,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = tvDetails,
          spoilersObfuscated = false,
        ),
      )
      .assertOpenUrlTab {
        assertThat(awaitItem()).isEqualTo(
          "https://www.themoviedb.org/tv/2316-the-office",
        )
      }
      .onMediaSourceClick(RatingSource.IMDB)
      .assertOpenUrlTab {
        assertThat(awaitItem()).isEqualTo("https://www.imdb.com/title/tt0386676")
      }
      .onMediaSourceClick(RatingSource.TRAKT)
      .assertOpenUrlTab {
        assertThat(awaitItem()).isEqualTo("https://trakt.tv/shows/tt0386676")
      }
  }

  @Test
  fun `test onMediaSourceClick for movie emits openUrl`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(movieDetails.id, MediaType.MOVIE)
      .buildViewModel()
      .onMediaSourceClick(RatingSource.TMDB)
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(550).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = movieDetails.id,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = movieDetails,
          spoilersObfuscated = false,
        ),
      )
      .assertOpenUrlTab {
        assertThat(awaitItem()).isEqualTo(
          "https://www.themoviedb.org/movie/550-fight-club",
        )
      }
      .onMediaSourceClick(RatingSource.IMDB)
      .assertOpenUrlTab {
        assertThat(awaitItem()).isEqualTo("https://www.imdb.com/title/tt0137523")
      }
      .onMediaSourceClick(RatingSource.TRAKT)
      .assertOpenUrlTab {
        assertThat(awaitItem()).isEqualTo("https://trakt.tv/movies/tt0137523")
      }
  }

  @Test
  fun `test onMediaSourceClick for movie emits openUrls`() = runTest {
    val mediaId = MediaDetailsFactory.FightClub().id

    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails.copy(externalIds = ExternalIds(imdbId = null)),
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(movieDetails.id, MediaType.MOVIE)
      .buildViewModel()
      .onMediaSourceClick(RatingSource.TMDB)
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = movieDetails.id,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = movieDetails.copy(externalIds = ExternalIds(imdbId = null)),
          spoilersObfuscated = false,
        ),
      )
      .assertOpenUrlTab {
        assertThat(awaitItem()).isEqualTo(
          "https://www.themoviedb.org/movie/550-fight-club",
        )
      }
      .onMediaSourceClick(RatingSource.IMDB)
      .assertOpenUrlTab { expectNoEvents() }
      .onMediaSourceClick(RatingSource.TRAKT)
      .assertOpenUrlTab { expectNoEvents() }
  }

  @Test
  fun `test getMediaDetails with RatingSuccess updates RatingCount`() = runTest {
    testRobot
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.IMDB,
            ),
          ),
          Result.success(
            MediaDetailsResult.RatingSuccess(RatingCountFactory.imdb()),
          ),
        ),
      )
      .withNavArguments(movieDetails.id, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(550).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = movieDetails.id,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = movieDetails.copy(
            ratingCount = RatingCountFactory.imdb(),
          ),
          ratingSource = RatingSource.IMDB,
          spoilersObfuscated = false,
        ),
      )
  }

  @Test
  fun `test onTabSelected updates selectedTabIndex`() {
    testRobot
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = movieDetails,
          ratingSource = RatingSource.TMDB,
          selectedTabIndex = 0,
        ),
      )
      .onTabSelected(1)
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = movieDetails,
          ratingSource = RatingSource.TMDB,
          selectedTabIndex = 1,
        ),
      )
  }

  @Test
  fun `test onDeleteRequest on TV media with success overrides seasons`() {
    testRobot
      .mockPermissions(ProfilePermission.entries)
      .mockGetSeasonProgress(flowOf(emptyList()))
      .mockGetUserShowStatus(flowOf(null))
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = tvDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(
            MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultTvItems),
          ),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Tv.requested(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasonsAllRequested())
          },
          mediaId = mediaId,
          isLoading = false,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.allRequested().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.ManageTvShow,
            DetailActionItem.CreateIssue,
          ),
          ratingSource = RatingSource.TMDB,
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.requested(),
          permissions = ProfilePermission.entries,
        ),
      )
      .mockDeleteRequest(
        response = flowOf(
          Result.success(JellyseerrMediaInfoFactory.Tv.unknown()),
        ),
      )
      .onDeleteRequest(3)
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasons())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.all().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.Request,
          ),
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.unknown(),
          snackbarMessage = SnackbarMessage.from(
            text = UIText.ResourceText(
              R.string.feature_details_jellyseerr_success_request_delete,
            ),
          ),
          permissions = ProfilePermission.entries,
        ),
      )
  }

  @Test
  fun `test onDeleteRequest on Movie media with success updates status`() = runTest {
    testRobot
      .withNavArguments(mediaId, MediaType.MOVIE)
      .mockPermissions(ProfilePermission.entries)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultItems)),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Movie.processing(),
            ),
          ),
        ),
      )
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          mediaDetails = movieDetails,
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.ManageMovie,
          ),
          ratingSource = RatingSource.TMDB,
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.processing(),
          permissions = ProfilePermission.entries,
        ),
      )
      .mockDeleteRequest(
        response = flowOf(
          Result.success(JellyseerrMediaInfoFactory.Movie.unknown()),
        ),
      )
      .expectUiStates(
        action = {
          onDeleteRequest(3)
        },
        uiStates = listOf(
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = movieDetails,
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.ManageMovie,
            ),
            jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.processing(),
            permissions = ProfilePermission.entries,
          ),
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            isLoading = true,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = movieDetails,
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.ManageMovie,
            ),
            jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.processing(),
            permissions = ProfilePermission.entries,
          ),
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = movieDetails,
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.Request,
            ),
            jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.unknown(),
            snackbarMessage = SnackbarMessage.from(
              text = UIText.ResourceText(
                R.string.feature_details_jellyseerr_success_request_delete,
              ),
            ),
            permissions = ProfilePermission.entries,
          ),
        ),
      )
  }

  @Test
  fun `test onDeleteRequest on TV media with failure`() {
    testRobot
      .mockPermissions(ProfilePermission.entries)
      .mockGetSeasonProgress(flowOf(emptyList()))
      .mockGetUserShowStatus(flowOf(null))
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = tvDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(
            MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultTvItems),
          ),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Tv.requested(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasonsAllRequested())
          },
          mediaId = mediaId,
          isLoading = false,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.allRequested().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.ManageTvShow,
            DetailActionItem.CreateIssue,
          ),
          ratingSource = RatingSource.TMDB,
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.requested(),
          permissions = ProfilePermission.entries,
        ),
      )
      .mockDeleteRequest(
        response = flowOf(
          Result.failure(Exception("Failed to delete request")),
        ),
      )
      .onDeleteRequest(3)
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasonsAllRequested())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.allRequested().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.ManageTvShow,
            DetailActionItem.CreateIssue,
          ),
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.requested(),
          snackbarMessage = SnackbarMessage.from(
            text = UIText.ResourceText(
              R.string.feature_details_jellyseerr_failed_request_delete,
            ),
          ),
          permissions = ProfilePermission.entries,
        ),
      )
  }

  @Test
  fun `test onDeleteMedia and file on TV media with success`() = runTest {
    testRobot
      .mockGetSeasonProgress(response = flowOf(emptyList()))
      .mockGetUserShowStatus(response = flowOf(null))
      .mockPermissions(ProfilePermission.entries)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = tvDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(
            MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultTvItems),
          ),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Tv.requested(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasonsAllRequested())
          },
          mediaId = mediaId,
          isLoading = false,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.allRequested().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.ManageTvShow,
            DetailActionItem.CreateIssue,
          ),
          ratingSource = RatingSource.TMDB,
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.requested(),
          permissions = ProfilePermission.entries,
        ),
      )
      .mockDeleteMedia(
        response = Result.success(Unit),
      )
      .onDeleteMedia(true)
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasons())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.all().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.Request,
          ),
          jellyseerrMediaInfo = null,
          snackbarMessage = SnackbarMessage.from(
            text = UIText.ResourceText(
              R.string.feature_details_jellyseerr_success_media_delete,
              "The Office",
            ),
          ),
          permissions = ProfilePermission.entries,
        ),
      )
  }

  @Test
  fun `test onDeleteMedia and file on TV with success`() = runTest {
    testRobot
      .mockGetSeasonProgress(flowOf(emptyList()))
      .mockGetUserShowStatus(flowOf(null))
      .mockPermissions(ProfilePermission.entries)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = tvDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(
            MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultTvItems),
          ),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Tv.requested(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasonsAllRequested())
          },
          mediaId = mediaId,
          isLoading = false,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.allRequested().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.ManageTvShow,
            DetailActionItem.CreateIssue,
          ),
          ratingSource = RatingSource.TMDB,
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.requested(),
          permissions = ProfilePermission.entries,
        ),
      )
      .mockDeleteMedia(
        response = Result.success(Unit),
      )
      .onDeleteMedia(false)
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasons())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.all().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.Request,
          ),
          jellyseerrMediaInfo = null,
          permissions = ProfilePermission.entries,
          snackbarMessage = SnackbarMessage.from(
            text = UIText.ResourceText(
              R.string.feature_details_jellyseerr_success_media_delete,
              "The Office",
            ),
          ),
        ),
      )
  }

  @Test
  fun `test onDeleteMedia and file on TV with failure`() = runTest {
    testRobot
      .mockGetSeasonProgress(response = flowOf(emptyList()))
      .mockGetUserShowStatus(response = flowOf(null))
      .mockPermissions(ProfilePermission.entries)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = tvDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(
            MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultTvItems),
          ),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Tv.requested(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasonsAllRequested())
          },
          mediaId = mediaId,
          isLoading = false,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.allRequested().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.ManageTvShow,
            DetailActionItem.CreateIssue,
          ),
          ratingSource = RatingSource.TMDB,
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.requested(),
          permissions = ProfilePermission.entries,
        ),
      )
      .mockDeleteMedia(
        response = Result.failure(Exception("Failed to delete media")),
      )
      .expectUiStates(
        action = { onDeleteMedia(false) },
        uiStates = listOf(
          createUiState(
            mediaType = MediaType.TV,
            tabs = TvTab.entries,
            forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
              withAbout(DetailsDataFactory.Tv.about())
              withSeasons(DetailsDataFactory.Tv.seasonsAllRequested())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = tvDetails.copy(
              seasons = SeasonFactory.allRequested().filterNot { it.seasonNumber == 0 },
            ),
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.AddShow,
              DetailActionItem.ManageTvShow,
              DetailActionItem.CreateIssue,
            ),
            jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.requested(),
            snackbarMessage = null,
            permissions = ProfilePermission.entries,
          ),
          createUiState(
            mediaType = MediaType.TV,
            tabs = TvTab.entries,
            forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
              withAbout(DetailsDataFactory.Tv.about())
              withSeasons(DetailsDataFactory.Tv.seasonsAllRequested())
            },
            mediaId = mediaId,
            isLoading = true,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = tvDetails.copy(
              seasons = SeasonFactory.allRequested().filterNot { it.seasonNumber == 0 },
            ),
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.AddShow,
              DetailActionItem.ManageTvShow,
              DetailActionItem.CreateIssue,
            ),
            jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.requested(),
            snackbarMessage = null,
            permissions = ProfilePermission.entries,
          ),
          createUiState(
            mediaType = MediaType.TV,
            tabs = TvTab.entries,
            forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
              withAbout(DetailsDataFactory.Tv.about())
              withSeasons(DetailsDataFactory.Tv.seasonsAllRequested())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = tvDetails.copy(
              seasons = SeasonFactory.allRequested().filterNot { it.seasonNumber == 0 },
            ),
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.AddShow,
              DetailActionItem.ManageTvShow,
              DetailActionItem.CreateIssue,
            ),
            jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.requested(),
            snackbarMessage = SnackbarMessage.from(
              text = UIText.ResourceText(
                R.string.feature_details_jellyseerr_failure_media_delete,
                "The Office",
              ),
            ),
            permissions = ProfilePermission.entries,
          ),
        ),
      )
  }

  @Test
  fun `test onDeleteMedia and file on Movie with success`() = runTest {
    testRobot
      .mockPermissions(ProfilePermission.entries)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultItems)),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Movie.processing(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          mediaDetails = movieDetails,
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.ManageMovie,
          ),
          ratingSource = RatingSource.TMDB,
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.processing(),
          permissions = ProfilePermission.entries,
        ),
      )
      .mockDeleteMedia(response = Result.success(Unit))
      .expectUiStates(
        action = { onDeleteMedia(true) },
        uiStates = listOf(
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = movieDetails,
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.ManageMovie,
            ),
            jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.processing(),
            permissions = ProfilePermission.entries,
          ),
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            isLoading = true,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = movieDetails,
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.ManageMovie,
            ),
            jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.processing(),
            permissions = ProfilePermission.entries,
          ),
          createUiState(
            mediaType = MediaType.MOVIE,
            tabs = MovieTab.entries,
            forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
              withAbout(DetailsDataFactory.Movie.about())
              withCast(DetailsDataFactory.Movie.cast())
            },
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = movieDetails,
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.Request,
            ),
            jellyseerrMediaInfo = null,
            snackbarMessage = SnackbarMessage.from(
              text = UIText.ResourceText(
                R.string.feature_details_jellyseerr_success_media_delete,
                "Fight Club",
              ),
            ),
            permissions = ProfilePermission.entries,
          ),
        ),
      )
  }

  @Test
  fun `test fetch media info without manage permissions and requests does not add manage action`() =
    runTest {
      testRobot
        .mockPermissions(emptyList())
        .mockGetSeasonProgress(response = flowOf(emptyList()))
        .mockGetUserShowStatus(response = flowOf(null))
        .mockFetchMediaDetails(
          response = flowOf(
            Result.success(
              MediaDetailsResult.DetailsSuccess(
                mediaDetails = tvDetails,
                ratingSource = RatingSource.TMDB,
              ),
            ),
            Result.success(
              MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultTvItems),
            ),
            Result.success(
              MediaDetailsResult.JellyseerrDetails.Requested(
                JellyseerrMediaInfoFactory.Tv.emptyRequests(),
              ),
            ),
          ),
        )
        .withNavArguments(mediaId, MediaType.TV)
        .buildViewModel()
        .assertViewState(
          createUiState(
            mediaType = MediaType.TV,
            tabs = TvTab.entries,
            forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
              withAbout(DetailsDataFactory.Tv.about())
              withSeasons(
                DetailsDataFactory.Tv.seasonsPartiallyAvailable(),
              )
            },
            jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.emptyRequests(),
            mediaId = mediaId,
            isLoading = false,
            userDetails = AccountMediaDetails.initial,
            mediaDetails = tvDetails.copy(
              seasons = SeasonFactory.partiallyAvailable().filterNot { it.seasonNumber == 0 },
            ),
            actionButtons = listOf(
              DetailActionItem.Rate,
              DetailActionItem.Watchlist,
              DetailActionItem.Favorite,
              DetailActionItem.List,
              DetailActionItem.AddShow,
            ),
          ),
        )
    }

  @Test
  fun `test fetch media info with only requests adds manage action`() = runTest {
    testRobot
      .mockPermissions(emptyList())
      .mockGetSeasonProgress(response = flowOf(emptyList()))
      .mockGetUserShowStatus(response = flowOf(null))
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = tvDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(
            MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultTvItems),
          ),
          Result.success(
            MediaDetailsResult.JellyseerrDetails.Requested(
              JellyseerrMediaInfoFactory.Tv.partiallyAvailable(),
            ),
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(mediaId).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(
              DetailsDataFactory.Tv.seasonsPartiallyAvailable(),
            )
          },
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Tv.partiallyAvailable(),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = tvDetails.copy(
            seasons = SeasonFactory.partiallyAvailable().filterNot { it.seasonNumber == 0 },
          ),
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.AddShow,
            DetailActionItem.ManageTvShow,
          ),
        ),
      )
  }

  @Test
  fun `test update media info for movie with request and no permission`() = runTest {
    testRobot
      .mockPermissions(emptyList())
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultItems)),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onUpdateMediaInfo(
        JellyseerrMediaRequestResponseFactory.movieWithRequest().mediaInfo,
      )
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.ManageMovie,
          ),
          jellyseerrMediaInfo = JellyseerrMediaRequestResponseFactory.movieWithRequest().mediaInfo,
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = movieDetails,
          permissions = emptyList(),
        ),
      )
  }

  @Test
  fun `test fetch watch providers with visible streaming providers preference`() = runTest {
    testRobot
      .mockFetchWatchProvidersResponse(
        streamingServicesVisible = true,
        response = Result.success(WatchProvidersFactory.all),
      )
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = movieDetails,
          ratingSource = RatingSource.TMDB,
          watchProviders = LCEState.Content(
            data = WatchProvidersFactory.all,
          ),
        ),
      )
  }

  @Test
  fun `test fetch watch providers with failure`() = runTest {
    testRobot
      .mockFetchWatchProvidersResponse(
        streamingServicesVisible = true,
        response = Result.failure(AppException.Unknown("Failed to get providers")),
      )
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = movieDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = movieDetails,
          ratingSource = RatingSource.TMDB,
          watchProviders = null,
        ),
      )
  }

  @Test
  fun `test observe season progress`() = runTest {
    testRobot
      .mockGetSeasonProgress(
        flowOf(listOf(SeasonProgress(seasonNumber = 1, watchedCount = 5))),
      )
      .mockGetUserShowStatus(flowOf(null))
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = tvDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(tvDetails.id, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(2316).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasons())
          },
          mediaId = tvDetails.id,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = tvDetails,
          ratingSource = RatingSource.TMDB,
          seasonProgress = listOf(SeasonProgress(seasonNumber = 1, watchedCount = 5)),
        ),
      )
  }

  @Test
  fun `test observe user show status`() = runTest {
    testRobot
      .mockGetSeasonProgress(flowOf(emptyList()))
      .mockGetUserShowStatus(flowOf(null, UserShowStatus.WATCHING))
      .mockFetchMediaDetails(
        response = defaultDetails(
          MediaDetailsResult.DetailsSuccess(
            mediaDetails = tvDetails,
            ratingSource = RatingSource.TMDB,
          ),
        ),
      )
      .withNavArguments(tvDetails.id, MediaType.TV)
      .buildViewModel()
      .assertViewState(
        createUiState(
          mediaType = MediaType.TV,
          tabs = TvTab.entries,
          forms = DetailsFormFactory.Tv.loading(2316).toTvWzd {
            withAbout(DetailsDataFactory.Tv.about())
            withSeasons(DetailsDataFactory.Tv.seasons())
          },
          mediaId = tvDetails.id,
          isLoading = false,
          userDetails = AccountMediaDetailsFactory.NotRated(),
          mediaDetails = tvDetails,
          ratingSource = RatingSource.TMDB,
          userShowStatus = UserShowStatus.WATCHING,
        ),
      )
  }

  @Test
  fun `test report issue action is not available without issue permissions`() = runTest {
    val permissions = ProfilePermission.entries
      .minus(
        setOf(
          ProfilePermission.ADMIN,
          ProfilePermission.CREATE_ISSUES,
          ProfilePermission.MANAGE_ISSUES,
        ),
      )

    testRobot
      .mockPermissions(permissions)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultItems)),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onUpdateMediaInfo(
        JellyseerrMediaRequestResponseFactory.movie().copy(
          message = "Success",
        ).mediaInfo,
      )
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.ManageMovie,
          ),
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.available(),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = movieDetails,
          permissions = permissions,
        ),
      )
  }

  @Test
  fun `test report issue action is not available on unavailable media`() = runTest {
    val permissions = ProfilePermission.entries

    testRobot
      .mockPermissions(permissions)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultItems)),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onUpdateMediaInfo(
        JellyseerrMediaInfoFactory.Movie.processing(),
      )
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.ManageMovie,
          ),
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.processing(),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = movieDetails,
          permissions = permissions,
        ),
      )
  }

  @Test
  fun `test report issue action is available with create issue permission`() = runTest {
    val permissions = ProfilePermission.entries
      .minus(
        setOf(
          ProfilePermission.ADMIN,
          ProfilePermission.MANAGE_ISSUES,
        ),
      )

    testRobot
      .mockPermissions(permissions)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultItems)),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onUpdateMediaInfo(
        JellyseerrMediaInfoFactory.Movie.available(),
      )
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.ManageMovie,
            DetailActionItem.CreateIssue,
          ),
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.available(),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = movieDetails,
          permissions = permissions,
        ),
      )
  }

  @Test
  fun `test report issue action is available with manage issue permission`() = runTest {
    val permissions = ProfilePermission.entries
      .minus(
        setOf(
          ProfilePermission.ADMIN,
          ProfilePermission.CREATE_ISSUES,
        ),
      )

    testRobot
      .mockPermissions(permissions)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultItems)),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onUpdateMediaInfo(
        JellyseerrMediaInfoFactory.Movie.available(),
      )
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.ManageMovie,
            DetailActionItem.CreateIssue,
          ),
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.available(),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = movieDetails,
          permissions = permissions,
        ),
      )
  }

  @Test
  fun `test report issue action is available with admin permission`() = runTest {
    val permissions = listOf(ProfilePermission.ADMIN)

    testRobot
      .mockPermissions(permissions)
      .mockFetchMediaDetails(
        response = flowOf(
          Result.success(
            MediaDetailsResult.DetailsSuccess(
              mediaDetails = movieDetails,
              ratingSource = RatingSource.TMDB,
            ),
          ),
          Result.success(MediaDetailsResult.ActionButtonsSuccess(DetailActionItem.defaultItems)),
        ),
      )
      .withNavArguments(mediaId, MediaType.MOVIE)
      .buildViewModel()
      .onUpdateMediaInfo(
        JellyseerrMediaInfoFactory.Movie.available(),
      )
      .assertViewState(
        createUiState(
          mediaType = MediaType.MOVIE,
          tabs = MovieTab.entries,
          forms = DetailsFormFactory.Movie.loading(mediaId).toMovieWzd {
            withAbout(DetailsDataFactory.Movie.about())
            withCast(DetailsDataFactory.Movie.cast())
          },
          actionButtons = listOf(
            DetailActionItem.Rate,
            DetailActionItem.Watchlist,
            DetailActionItem.Favorite,
            DetailActionItem.List,
            DetailActionItem.ManageMovie,
            DetailActionItem.CreateIssue,
          ),
          jellyseerrMediaInfo = JellyseerrMediaInfoFactory.Movie.available(),
          mediaId = mediaId,
          isLoading = false,
          userDetails = AccountMediaDetails.initial,
          mediaDetails = movieDetails,
          permissions = permissions,
        ),
      )
  }

  private fun createUiState(
    mediaId: Long,
    mediaType: MediaType,
    isLoading: Boolean = false,
    mediaDetails: MediaDetails? = null,
    userDetails: AccountMediaDetails = AccountMediaDetails.initial,
    error: UIText? = null,
    trailer: Video? = null,
    tabs: Set<Tab> = emptySet(),
    forms: DetailsForms = emptyMap(),
    selectedTabIndex: Int = 0,
    ratingSource: RatingSource = RatingSource.TMDB,
    spoilersObfuscated: Boolean = false,
    actionButtons: List<DetailActionItem> = emptyList(),
    jellyseerrMediaInfo: JellyseerrMediaInfo? = null,
    permissions: List<ProfilePermission> = emptyList(),
    snackbarMessage: SnackbarMessage? = null,
    accountDataState: Map<AccountDataSection, Boolean> = AccountDataSection
      .entries
      .associateWith { false },
    navigateToLogin: Boolean? = null,
    watchProviders: LCEState<WatchProviders>? = null,
    seasonProgress: List<SeasonProgress> = emptyList(),
    userShowStatus: UserShowStatus? = null,
  ) = DetailsViewState.initial(
    isLoading = isLoading,
    mediaId = mediaId,
    mediaType = mediaType,
    tabs = tabs,
    forms = forms,
  ).copy(
    error = error,
    trailer = trailer,
    mediaDetails = mediaDetails,
    userDetails = userDetails,
    selectedTabIndex = selectedTabIndex,
    ratingSource = ratingSource,
    spoilersObfuscated = spoilersObfuscated,
    actionButtons = actionButtons,
    jellyseerrMediaInfo = jellyseerrMediaInfo,
    permissions = permissions,
    snackbarMessage = snackbarMessage,
    accountDataState = accountDataState,
    navigateToLogin = navigateToLogin,
    watchProviders = watchProviders,
    seasonsProgress = seasonProgress,
    userShowStatus = userShowStatus,
  )
}
