package com.divinelink.feature.user.data

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.divinelink.core.model.media.MediaType
import com.divinelink.core.model.tab.MediaTab
import com.divinelink.core.model.ui.SwitchPreferencesAction
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.feature.user.data.section.UserDataSectionUiState
import kotlinx.coroutines.launch

@Composable
fun UserDataScreenContent(
  state: UserDataSectionUiState,
  onSwitchPreferences: (SwitchPreferencesAction) -> Unit,
  onTabSelected: (Int) -> Unit,
  onNavigate: (Navigation) -> Unit,
) {
  val scope = rememberCoroutineScope()
  val pagerState = rememberPagerState(
    initialPage = state.selectedTabIndex,
    pageCount = { state.tabs.size },
  )

  LaunchedEffect(pagerState) {
    snapshotFlow { pagerState.currentPage }.collect { page ->
      onTabSelected(page)
    }
  }

  Column {
    UserDataTabs(
      tabs = state.tabs,
      selectedIndex = state.selectedTabIndex,
      onClick = { scope.launch { pagerState.animateScrollToPage(it) } },
    )

    HorizontalPager(
      modifier = Modifier
        .fillMaxSize(),
      state = pagerState,
    ) { page ->
      state.tabs.keys.elementAt(page).let { tab ->
        when (tab) {
          MediaTab.Movie -> UserDataContent(
            section = state.section,
            mediaType = MediaType.MOVIE,
            onNavigate = onNavigate,
            onSwitchPreferences = onSwitchPreferences,
          )
          MediaTab.TV -> UserDataContent(
            section = state.section,
            mediaType = MediaType.TV,
            onNavigate = onNavigate,
            onSwitchPreferences = onSwitchPreferences,
          )
        }
      }
    }
  }
}

