package com.divinelink.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import com.divinelink.core.designsystem.theme.dimensions
import com.divinelink.core.model.DisplayMessage
import com.divinelink.core.model.UIText
import com.divinelink.core.ui.Previews
import com.divinelink.core.ui.composition.PreviewLocalProvider
import com.divinelink.core.ui.fromHtml
import com.divinelink.core.ui.getString
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun DisplayMessageSection(
  modifier: Modifier = Modifier,
  message: DisplayMessage?,
  duration: DisplayMessageDuration = DisplayMessageDuration.SHORT,
  onTimeout: () -> Unit,
) {
  var progress by rememberSaveable { mutableFloatStateOf(1f) }
  val currentJob = remember { mutableStateOf<Job?>(null) }
  val scope = rememberCoroutineScope()

  val containerColor by animateColorAsState(
    targetValue = when (message) {
      is DisplayMessage.Success -> MaterialTheme.colorScheme.primaryContainer
      is DisplayMessage.Warning -> MaterialTheme.colorScheme.surfaceContainer
      is DisplayMessage.Error -> MaterialTheme.colorScheme.errorContainer
      else -> MaterialTheme.colorScheme.surfaceContainerLow
    },
    label = "Container color animation",
  )

  val primary by animateColorAsState(
    targetValue = when (message) {
      is DisplayMessage.Success -> MaterialTheme.colorScheme.primary
      is DisplayMessage.Warning -> MaterialTheme.colorScheme.surface
      is DisplayMessage.Error -> MaterialTheme.colorScheme.error
      else -> MaterialTheme.colorScheme.surface
    },
    label = "Primary color animation",
  )

  val color by animateColorAsState(
    targetValue = when (message) {
      is DisplayMessage.Success -> MaterialTheme.colorScheme.onPrimaryContainer
      is DisplayMessage.Error -> MaterialTheme.colorScheme.onErrorContainer
      is DisplayMessage.Warning -> MaterialTheme.colorScheme.onSurface
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    },
    label = "Color animation",
  )

  LaunchedEffect(message) {
    if (message == null) {
      currentJob.value?.cancel()
      progress = 0f
      onTimeout()
    } else {
      progress = 1f
      currentJob.value?.cancel()
      if (duration != DisplayMessageDuration.INDEFINITE) {
        currentJob.value = scope.launch {
          animate(1f, 0f, animationSpec = tween(duration.value)) { value, _ ->
            progress = value
          }
          onTimeout()
        }
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      currentJob.value?.cancel()
    }
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(MaterialTheme.dimensions.keyline_8)
      .clip(MaterialTheme.shapes.medium)
      .clickable { onTimeout() }
      .background(containerColor),
  ) {
    Text(
      text = message?.message?.getString()?.fromHtml() ?: AnnotatedString(""),
      modifier = Modifier
        .align(Alignment.CenterStart)
        .padding(MaterialTheme.dimensions.keyline_16),
      color = color,
      style = MaterialTheme.typography.bodySmall,
    )
    if (duration != DisplayMessageDuration.INDEFINITE) {
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.BottomCenter),
        color = primary,
        trackColor = containerColor,
      )
    }
  }
}

enum class DisplayMessageDuration(val value: Int) {
  SHORT(5000),
  LONG(25000),
  INDEFINITE(Int.MAX_VALUE),
}

@Composable
@Previews
fun DisplayMessageSectionPreview() {
  PreviewLocalProvider {
    Column(
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.keyline_8),
    ) {
      DisplayMessageSection(
        message = DisplayMessage.Success(UIText.StringText("This is a <b>success message</b>")),
        onTimeout = {},
      )
      DisplayMessageSection(
        message = DisplayMessage.Error(UIText.StringText("This is an <b>error message</b>")),
        onTimeout = {},
      )
      DisplayMessageSection(
        message = null,
        onTimeout = {},
      )
      DisplayMessageSection(
        message = DisplayMessage.Error(UIText.StringText("This is an <b>error message</b>")),
        duration = DisplayMessageDuration.INDEFINITE,
        onTimeout = {},
      )
    }
  }
}
