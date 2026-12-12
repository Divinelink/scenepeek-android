package com.divinelink.feature.user.data

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.divinelink.core.designsystem.theme.dimensions
import com.divinelink.core.model.tab.MediaTab
import com.divinelink.core.ui.TestTags
import com.divinelink.core.ui.extension.format
import org.jetbrains.compose.resources.stringResource

@Composable
fun UserDataTabs(
  tabs: Map<MediaTab, Int?>,
  selectedIndex: Int,
  onClick: (Int) -> Unit,
) {
  SecondaryTabRow(selectedTabIndex = selectedIndex) {
    tabs.keys.forEachIndexed { index, tab ->
      Tab(
        modifier = Modifier.testTag(TestTags.Watchlist.TAB_BAR.format(tab.value)),
        text = {
          FlowRow(
            verticalArrangement = Arrangement.Center,
            horizontalArrangement = Arrangement.Center,
          ) {
            Text(
              text = stringResource(tab.titleRes),
              color = if (index == selectedIndex) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            )
            AnimatedVisibility(visible = tabs[tab] != null) {
              Text(
                modifier = Modifier.padding(start = MaterialTheme.dimensions.keyline_4),
                text = "(${tabs[tab] ?: 0})",
                color = if (index == selectedIndex) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              )
            }
          }
        },
        selected = index == selectedIndex,
        onClick = { onClick(index) },
      )
    }
  }
}
