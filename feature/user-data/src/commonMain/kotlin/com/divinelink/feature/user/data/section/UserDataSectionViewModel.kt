package com.divinelink.feature.user.data.section

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.divinelink.core.data.shared.UserDataRepository
import com.divinelink.core.model.tab.MediaTab
import com.divinelink.core.navigation.route.Navigation
import com.divinelink.feature.user.data.UserDataForm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UserDataSectionViewModel(
  route: Navigation.UserDataRoute,
  userDataRepository: UserDataRepository,
) : ViewModel() {

  private val _uiState: MutableStateFlow<UserDataSectionUiState> = MutableStateFlow(
    UserDataSectionUiState.initial(
      route.section,
    ),
  )
  val uiState: StateFlow<UserDataSectionUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      userDataRepository
        .state
        .collect { dataState ->
          _uiState.update { state ->
            state.copy(
              tabs = dataState.mediaSizes[route.section] ?: mapOf(
                MediaTab.Movie to null,
                MediaTab.TV to null,
              ),
              error = if (dataState.authError) {
                UserDataForm.Error.Unauthenticated
              } else {
                null
              },
            )
          }
        }
    }
  }

  fun onSelectTab(page: Int) {
    _uiState.update { state ->
      state.copy(selectedTabIndex = page)
    }
  }
}
