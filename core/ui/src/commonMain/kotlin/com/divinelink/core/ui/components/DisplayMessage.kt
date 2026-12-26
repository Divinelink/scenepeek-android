package com.divinelink.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.divinelink.core.model.DisplayMessage

@Composable
fun DisplayMessage(
  modifier: Modifier = Modifier,
  message: DisplayMessage?,
  duration: DisplayMessageDuration = DisplayMessageDuration.SHORT,
  onTimeout: () -> Unit,
) {
  AnimatedVisibility(
    modifier = modifier.fillMaxWidth(),
    visible = message != null,
  ) {
    DisplayMessageSection(
      message = message,
      duration = duration,
      onTimeout = onTimeout,
    )
  }
}
