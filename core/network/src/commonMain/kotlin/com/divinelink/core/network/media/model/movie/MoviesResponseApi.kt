package com.divinelink.core.network.media.model.movie

import com.divinelink.core.commons.extensions.round
import com.divinelink.core.model.PaginationData
import com.divinelink.core.model.media.MediaItem
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@Serializable
data class MoviesResponseApi(
  val page: Int,
  val results: List<MovieResponseApi>,
  @SerialName("total_pages") val totalPages: Int,
  @SerialName("total_results") val totalResults: Int,
)

@Serializable
data class MovieResponseApi
@OptIn(ExperimentalSerializationApi::class)
constructor(
  val adult: Boolean,
  @SerialName("backdrop_path") val backdropPath: String?,
  @SerialName("genre_ids") val genreIds: List<Int>?,
  val id: Long,
  @SerialName("original_language") val originalLanguage: String,
  @JsonNames("original_title", "original_name") val originalTitle: String,
  val overview: String,
  val popularity: Double?,
  @SerialName("poster_path") val posterPath: String?,
  @SerialName("release_date") val releaseDate: String?,
  @JsonNames("name", "title") val title: String,
  val video: Boolean?,
  @SerialName("vote_average") val voteAverage: Double?,
  @SerialName("vote_count") val voteCount: Int?,
  val rating: Double? = null,
)

fun MoviesResponseApi.map(): PaginationData<MediaItem.Media> = PaginationData(
  page = page,
  totalPages = totalPages,
  totalResults = totalResults,
  list = this.results.map(MovieResponseApi::toMovie),
)

fun MovieResponseApi.toMovie() = MediaItem.Media.Movie(
  id = this.id,
  posterPath = this.posterPath ?: "",
  releaseDate = this.releaseDate ?: "",
  backdropPath = this.backdropPath,
  name = this.title,
  voteAverage = this.voteAverage?.round(1) ?: 0.0,
  voteCount = this.voteCount ?: 0,
  overview = this.overview,
  saved = false,
  popularity = popularity ?: 0.0,
  accountRating = rating?.toFloat(),
)
