package com.divinelink.core.ui.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.divinelink.core.designsystem.theme.dimensions
import com.divinelink.core.ui.TestTags

@Composable
fun LazyColumnWithBottomActions(
  reverseLayout: Boolean = false,
  verticalArrangement: Arrangement.Vertical = if (!reverseLayout) {
    Arrangement.Top
  } else {
    Arrangement.Bottom
  },
  loading: Boolean,
  content: LazyListScope.() -> Unit,
  actions: @Composable ColumnScope.() -> Unit,
) {
  val density = LocalDensity.current

  Box {
    var actionsSize by remember { mutableStateOf(0.dp) }

    AnimatedVisibility(visible = loading) {
      LinearProgressIndicator(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .testTag(TestTags.LINEAR_LOADING_INDICATOR)
          .fillMaxWidth(),
      )
    }

    LazyColumn(
      modifier = Modifier
        .testTag(TestTags.LAZY_COLUMN)
        .padding(
          top = MaterialTheme.dimensions.keyline_8,
          bottom = actionsSize.plus(MaterialTheme.dimensions.keyline_8),
        ),
      verticalArrangement = verticalArrangement,
    ) {
      content()
    }

    Column(
      modifier = Modifier
        .onSizeChanged { with(density) { actionsSize = it.height.toDp() } }
        .padding(horizontal = MaterialTheme.dimensions.keyline_16)
        .align(Alignment.BottomCenter)
        .fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.keyline_4),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      actions()
    }
  }
}
