package com.divinelink.feature.user.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.divinelink.core.commons.data
import com.divinelink.core.data.preferences.PreferencesRepository
import com.divinelink.core.data.shared.UserDataRepository
import com.divinelink.core.domain.FetchUserDataUseCase
import com.divinelink.core.domain.session.ObserveAccountUseCase
import com.divinelink.core.model.account.TMDBAccount
import com.divinelink.core.model.exception.AppException
import com.divinelink.core.model.exception.SessionException
import com.divinelink.core.model.sort.SortContext
import com.divinelink.core.model.sort.SortOption
import com.divinelink.core.model.ui.SortableSection
import com.divinelink.core.model.user.data.UserDataParameters
import com.divinelink.core.model.user.data.UserDataResponse
import com.divinelink.core.model.user.data.UserDataSection
import com.divinelink.core.navigation.route.Navigation.UserDataRoute
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UserDataViewModel(
  private val route: UserDataRoute,
  private val observeAccountUseCase: ObserveAccountUseCase,
  private val fetchUserDataUseCase: FetchUserDataUseCase,
  private val userDataRepository: UserDataRepository,
  preferencesRepository: PreferencesRepository,
) : ViewModel() {

  private val _uiState: MutableStateFlow<UserDataUiState> = MutableStateFlow(
    UserDataUiState(
      section = route.section,
      page = 1,
      form = UserDataForm.Loading,
      canFetchMore = true,
      sortOption = SortOption.default(SortContext.UserData),
      mediaType = route.mediaType,
    ),
  )
  val uiState: StateFlow<UserDataUiState> = _uiState

  init {
    viewModelScope.launch {
      observeAccountUseCase.invoke(Unit).collect { result ->
        result.onSuccess {
          when (result.data) {
            TMDBAccount.Anonymous -> updateUiOnFailure(SessionException.Unauthenticated())
            TMDBAccount.Loading -> setLoading()
            is TMDBAccount.LoggedIn ->
              preferencesRepository
                .uiPreferences
                .mapNotNull { it.sortOption[SortableSection.UserData] }
                .distinctUntilChanged()
                .onEach { sortOption ->
                  _uiState.update { uiState -> uiState.copy(sortOption = sortOption) }
                  resetPages()
                  fetchUserData(
                    section = route.section,
                    refresh = true,
                  )
                }
                .launchIn(viewModelScope)
          }
        }.onFailure { throwable ->
          updateUiOnFailure(throwable)
          resetPages()
        }
      }
    }
  }

  fun onLoadMore() {
    val uiState = _uiState.value
    val section = uiState.section

    if (uiState.canFetchMore) {
      fetchUserData(
        section = section,
        refresh = false,
      )
    }
  }

  fun onRefresh() {
    setLoading()

    fetchUserData(
      section = uiState.value.section,
      refresh = false,
    )
  }

  private fun setLoading() {
    _uiState.update { uiState ->
      uiState.copy(form = UserDataForm.Loading)
    }
  }

  private fun fetchUserData(
    refresh: Boolean,
    section: UserDataSection,
  ) {
    viewModelScope.launch {
      fetchUserDataUseCase.invoke(
        UserDataParameters(
          page = uiState.value.page,
          sortOption = uiState.value.sortOption,
          section = section,
          mediaType = uiState.value.mediaType,
        ),
      ).distinctUntilChanged()
        .collect { result ->
          result
            .onSuccess { response ->
              updateUiOnSuccess(
                refresh = refresh,
                response = response,
              )
            }
            .onFailure { throwable ->
              updateUiOnFailure(
                throwable = throwable,
              )
            }
        }
    }
  }

  /**
   * Reset paginationData to 1 when the user logs out or when swipe to refresh is triggered.
   */
  private fun resetPages() {
    _uiState.update { uiState ->
      uiState.copy(
        page = 1,
      )
    }
  }

  private fun updateUiOnFailure(throwable: Throwable) {
    when (throwable) {
      is AppException.Offline -> _uiState.update {
        it.copy(
          form = UserDataForm.Error.Network,
        )
      }
      is SessionException.Unauthenticated -> {
        userDataRepository.setAuthError(true)
        _uiState.update {
          it.copy(form = UserDataForm.Error.Unauthenticated)
        }
      }
      else -> _uiState.update {
        it.copy(
          form = UserDataForm.Error.Unknown,
        )
      }
    }
  }

  private fun updateUiOnSuccess(
    refresh: Boolean,
    response: UserDataResponse,
  ) {
    _uiState.update { uiState ->
      val data = (uiState.form as? UserDataForm.Data)?.paginationData

      uiState.copy(
        form = UserDataForm.Data(
          mediaType = response.type,
          paginationData = if (refresh) {
            mapOf(1 to response.data)
          } else {
            data?.plus((response.page to response.data)) ?: mapOf(1 to response.data)
          },
          totalResults = response.totalResults,
        ),
        page = response.page + 1,
        canFetchMore = response.canFetchMore,
      ).run {
        userDataRepository.setMediaSize(route.section, mediaType, response.totalResults)
        userDataRepository.setAuthError(false)

        Napier.d("Updating Ui for ${response.type} with data ${response.data}")
        Napier.d("Can fetch more for ${response.type} is ${response.canFetchMore}")
        this
      }
    }
  }
}
