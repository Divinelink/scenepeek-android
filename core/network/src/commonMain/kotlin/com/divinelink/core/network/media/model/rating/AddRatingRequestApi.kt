package com.divinelink.core.network.media.model.rating

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class AddRatingRequestApi(
  open val id: Long,
  open val endpoint: String,
) {
  abstract val sessionId: String
  abstract val rating: Float

  @Serializable
  data class Movie(
    @SerialName("movie_id") val movieId: Long,
    override val sessionId: String,
    override val rating: Float,
  ) : AddRatingRequestApi(
    id = movieId,
    endpoint = "movie",
  )

  @Serializable
  data class TV(
    @SerialName("series_id") val seriesId: Long,
    override val sessionId: String,
    override val rating: Float,
  ) : AddRatingRequestApi(
    id = seriesId,
    endpoint = "tv",
  )
}
