package com.divinelink.core.model.account

import com.divinelink.core.commons.extensions.formatRoundedNumber

data class AccountMediaDetails(
  val id: Long,
  val favorite: Boolean,
  val rating: Float?,
  val watchlist: Boolean,
) {
  val beautifiedRating: String? = rating?.formatRoundedNumber()

  companion object {
    val initial = AccountMediaDetails(
      id = -1,
      favorite = false,
      rating = null,
      watchlist = false,
    )
  }
}
