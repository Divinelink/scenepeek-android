package com.divinelink.feature.user.data

import com.divinelink.core.model.media.MediaItem
import com.divinelink.core.model.media.MediaType
import com.divinelink.core.model.sort.SortOption
import com.divinelink.core.model.user.data.UserDataSection

data class UserDataUiState(
  val section: UserDataSection,
  val mediaType: MediaType,
  val page: Int,
  val form: UserDataForm<MediaItem.Media>,
  val canFetchMore: Boolean,
  val sortOption: SortOption,
)
