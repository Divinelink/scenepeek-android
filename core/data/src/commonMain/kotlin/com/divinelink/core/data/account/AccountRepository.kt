package com.divinelink.core.data.account

import com.divinelink.core.model.PaginationData
import com.divinelink.core.model.media.MediaItem
import com.divinelink.core.model.sort.SortOption
import kotlinx.coroutines.flow.Flow

interface AccountRepository {

  suspend fun fetchMoviesWatchlist(
    page: Int,
    sortOption: SortOption,
    accountId: String,
    sessionId: String,
  ): Flow<Result<PaginationData<MediaItem.Media>>>

  suspend fun fetchTvShowsWatchlist(
    page: Int,
    sortOption: SortOption,
    accountId: String,
    sessionId: String,
  ): Flow<Result<PaginationData<MediaItem.Media>>>

  suspend fun fetchRatedMovies(
    page: Int,
    sortOption: SortOption,
    accountId: String,
    sessionId: String,
  ): Flow<Result<PaginationData<MediaItem.Media>>>

  suspend fun fetchRatedTvShows(
    page: Int,
    sortOption: SortOption,
    accountId: String,
    sessionId: String,
  ): Flow<Result<PaginationData<MediaItem.Media>>>

  suspend fun fetchFavoriteMovies(
    page: Int,
    sortOption: SortOption,
    accountId: String,
    sessionId: String,
  ): Flow<Result<PaginationData<MediaItem.Media>>>

  suspend fun fetchFavoriteTvShows(
    page: Int,
    sortOption: SortOption,
    accountId: String,
    sessionId: String,
  ): Flow<Result<PaginationData<MediaItem.Media>>>

  suspend fun submitEpisodeRating(
    showId: Long,
    season: Int,
    number: Int,
    rating: Float,
  ): Result<Unit>

  suspend fun deleteEpisodeRating(
    showId: Long,
    season: Int,
    number: Int,
  ): Result<Unit>
}
