package com.divinelink.feature.settings.permission.localnetwork.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NetworkLocked
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.divinelink.core.designsystem.component.ScenePeekLazyColumn
import com.divinelink.core.designsystem.theme.dimensions
import com.divinelink.core.model.resources.Res
import com.divinelink.core.model.resources.needs_local_access_to_sync_with_seerr
import com.divinelink.core.ui.Previews
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.composition.PreviewLocalProvider
import com.divinelink.core.ui.resources.access_your_local_network
import com.divinelink.core.ui.resources.ask_again_later
import com.divinelink.core.ui.resources.enable_local_network_access
import com.divinelink.feature.settings.permission.localnetwork.LocalNetworkAccessAction
import org.jetbrains.compose.resources.stringResource

@Composable
fun LocalNetworkAccessContent(
  action: (LocalNetworkAccessAction) -> Unit,
) {
  ScenePeekLazyColumn(
    verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.keyline_8),
    horizontalAlignment = Alignment.CenterHorizontally,
    contentPadding = PaddingValues(
      top = MaterialTheme.dimensions.keyline_64,
    ),
  ) {
    item {
      Spacer(modifier = Modifier.height(height = MaterialTheme.dimensions.keyline_32))
      Icon(
        modifier = Modifier.size(MaterialTheme.dimensions.keyline_56),
        imageVector = Icons.Default.NetworkLocked,
        contentDescription = null,
      )
    }

    item {
      Text(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = MaterialTheme.dimensions.keyline_8)
          .padding(horizontal = MaterialTheme.dimensions.keyline_16),
        text = stringResource(UiString.access_your_local_network),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
      )
    }

    item {
      Text(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = MaterialTheme.dimensions.keyline_8)
          .padding(horizontal = MaterialTheme.dimensions.keyline_16),
        text = stringResource(Res.string.needs_local_access_to_sync_with_seerr),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
      )
    }

    item {
      Button(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = MaterialTheme.dimensions.keyline_16)
          .padding(horizontal = MaterialTheme.dimensions.keyline_16),
        onClick = { action(LocalNetworkAccessAction.AskLocalNetworkPermission) },
      ) {
        Text(stringResource(UiString.enable_local_network_access))
      }
    }

    item {
      OutlinedButton(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = MaterialTheme.dimensions.keyline_16),
        onClick = { action(LocalNetworkAccessAction.DismissPermission) },
      ) {
        Text(stringResource(UiString.ask_again_later))
      }
    }
  }
}

@Composable
@Previews
fun LocalNetworkAccessScreenContentPreview() {
  PreviewLocalProvider {
    LocalNetworkAccessContent(
      action = {},
    )
  }
}
