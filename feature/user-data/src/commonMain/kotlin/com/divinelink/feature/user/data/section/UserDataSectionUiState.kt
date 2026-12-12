package com.divinelink.feature.user.data.section

import androidx.compose.runtime.Immutable
import com.divinelink.core.model.details.media.DetailSection
import com.divinelink.core.model.tab.MediaTab
import com.divinelink.core.model.user.data.UserDataSection
import com.divinelink.feature.user.data.UserDataForm

@Immutable
data class UserDataSectionUiState(
  val section: UserDataSection,
  val selectedTabIndex: Int,
  val tabs: Map<MediaTab, Int?>,
  val error: UserDataForm.Error?,
) {
  companion object {
    fun initial(section: UserDataSection) = UserDataSectionUiState(
      section = section,
      selectedTabIndex = 0,
      tabs = mapOf(
        MediaTab.Movie to null,
        MediaTab.TV to null,
      ),
      error = null,
    )
  }
}
