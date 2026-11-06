package com.divinelink.core.commons.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class Debouncer(
  private val delayMillis: Long = 300L,
  private val coroutineScope: CoroutineScope,
) {
  private var job: Job? = null

  fun debounce(action: () -> Unit) {
    job?.cancel()
    job = coroutineScope.launch {
      delay(delayMillis.milliseconds)
      action()
    }
  }

  fun cancel() {
    job?.cancel()
  }
}
