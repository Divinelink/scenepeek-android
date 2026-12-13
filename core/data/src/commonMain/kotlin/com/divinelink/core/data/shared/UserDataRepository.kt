package com.divinelink.core.data.shared

import com.divinelink.core.model.media.MediaType
import com.divinelink.core.model.tab.MediaTab
import com.divinelink.core.model.user.data.UserDataSection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class UserDataRepository {
  private val _state = MutableStateFlow(UserDataState.initial)
  val state: StateFlow<UserDataState> = _state.asStateFlow()

  fun setMediaSize(
    section: UserDataSection,
    mediaType: MediaType,
    size: Int,
  ) {
    val mediaTab = when (mediaType) {
      MediaType.TV -> MediaTab.TV
      MediaType.MOVIE -> MediaTab.Movie
      MediaType.PERSON,
      MediaType.UNKNOWN,
        -> return
    }

    _state.update { currentState ->
      val currentSectionMap = currentState.mediaSizes[section] ?: emptyMap()

      val updatedSectionMap = currentSectionMap + (mediaTab to size)

      val updatedMediaSizes = currentState.mediaSizes + (section to updatedSectionMap)

      currentState.copy(mediaSizes = updatedMediaSizes)
    }
  }

  fun setAuthError(error: Boolean) {
    _state.update { it.copy(authError = error) }
  }

  fun clear() {
    _state.update { UserDataState.initial }
  }
}

data class UserDataState(
  val mediaSizes: Map<UserDataSection, Map<MediaTab, Int?>>,
  val authError: Boolean,
) {
  companion object {
    val initial = UserDataState(
      mediaSizes = UserDataSection.entries.associateWith {
        mapOf(
          MediaTab.Movie to null,
          MediaTab.TV to null,
        )
      },
      authError = false,
    )
  }
}
