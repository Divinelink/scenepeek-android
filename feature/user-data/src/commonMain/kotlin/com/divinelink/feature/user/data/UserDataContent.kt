package com.divinelink.feature.user.data

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.divinelink.core.designsystem.theme.LocalBottomNavigationPadding
import com.divinelink.core.model.UIText.ResourceText
import com.divinelink.core.model.media.MediaType
import com.divinelink.core.model.media.encodeToString
import com.divinelink.core.model.ui.SortableSection
import com.divinelink.core.model.ui.SwitchPreferencesAction
import com.divinelink.core.model.user.data.UserDataSection
import com.divinelink.core.model.user.data.UserDataSection.Ratings
import com.divinelink.core.model.user.data.UserDataSection.Watchlist
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.core.navigation.route.Navigation.ActionMenuRoute.Media
import com.divinelink.core.navigation.utilities.toRoute
import com.divinelink.core.ui.UiDrawable
import com.divinelink.core.ui.blankslate.BlankSlate
import com.divinelink.core.ui.blankslate.BlankSlateState.Custom
import com.divinelink.core.ui.components.LoadingContent
import com.divinelink.core.ui.list.ScrollableMediaContent
import com.divinelink.core.ui.resources.no_results
import com.divinelink.feature.user.data.resources.Res
import com.divinelink.feature.user.data.resources.empty_favorite_list_description
import com.divinelink.feature.user.data.resources.empty_favorite_list_title
import com.divinelink.feature.user.data.resources.feature_user_data_empty_movies_rating_description
import com.divinelink.feature.user.data.resources.feature_user_data_empty_movies_ratings
import com.divinelink.feature.user.data.resources.feature_user_data_empty_shows_rating_description
import com.divinelink.feature.user.data.resources.feature_user_data_empty_tv_shows_ratings
import com.divinelink.feature.user.data.resources.feature_user_data_empty_watchlist
import com.divinelink.feature.user.data.resources.feature_user_data_empty_watchlist_description
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun UserDataContent(
  section: UserDataSection,
  mediaType: MediaType,
  viewModel: UserDataViewModel = koinViewModel(key = "${section.value}:{${mediaType.value}") {
    parametersOf(
      Navigation.UserDataRoute(
        section,
        mediaType,
      ),
    )
  },
  onSwitchPreferences: (SwitchPreferencesAction) -> Unit,
  onNavigate: (Navigation) -> Unit,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  when (val form = state.form) {
    is UserDataForm.Loading -> LoadingContent()
    is UserDataForm.Error -> UserDataErrorContent(
      error = form,
      onRetry = viewModel::onRefresh,
      section = state.section,
    )
    is UserDataForm.Data -> if (form.isEmpty) {
      val (title, description) = when (form.mediaType to section) {
        MediaType.MOVIE to Ratings ->
          Res.string.feature_user_data_empty_movies_ratings to
            Res.string.feature_user_data_empty_movies_rating_description
        MediaType.TV to Ratings ->
          Res.string.feature_user_data_empty_tv_shows_ratings to
            Res.string.feature_user_data_empty_shows_rating_description
        MediaType.MOVIE to Watchlist ->
          Res.string.feature_user_data_empty_watchlist to
            Res.string.feature_user_data_empty_watchlist_description
        MediaType.TV to Watchlist ->
          Res.string.feature_user_data_empty_watchlist to
            Res.string.feature_user_data_empty_watchlist_description
        MediaType.MOVIE to UserDataSection.Favorites ->
          Res.string.empty_favorite_list_title to
            Res.string.empty_favorite_list_description
        MediaType.TV to UserDataSection.Favorites ->
          Res.string.empty_favorite_list_title to
            Res.string.empty_favorite_list_description
        else -> return
      }

      BlankSlate(
        modifier = Modifier.padding(bottom = LocalBottomNavigationPadding.current),
        uiState = Custom(
          icon = UiDrawable.no_results,
          title = ResourceText(title),
          description = ResourceText(description),
        ),
      )
    } else {
      ScrollableMediaContent(
        items = form.media,
        onClick = { media -> media.toRoute()?.let { route -> onNavigate(route) } },
        onLoadMore = viewModel::onLoadMore,
        onLongClick = { media ->
          onNavigate(Media(media.encodeToString()))
        },
        onSwitchPreferences = onSwitchPreferences,
        canLoadMore = state.canFetchMore,
        section = SortableSection.UserData,
      )
    }
  }
}
