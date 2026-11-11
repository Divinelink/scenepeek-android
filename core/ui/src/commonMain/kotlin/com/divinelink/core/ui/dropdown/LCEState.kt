package com.divinelink.core.ui.dropdown

sealed interface LCEState<out T> {
  data object Idle : LCEState<Nothing>
  data object Error : LCEState<Nothing>
  data object Loading : LCEState<Nothing>
  data class Content<T>(val data: T) : LCEState<T>
}
