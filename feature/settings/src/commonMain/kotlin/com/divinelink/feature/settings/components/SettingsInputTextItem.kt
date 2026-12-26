package com.divinelink.feature.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.divinelink.core.designsystem.theme.dimensions
import com.divinelink.core.ui.text.TextFieldMode

@Composable
fun SettingsInputTextItem(
  title: String,
  summary: String? = null,
  value: String?,
  mode: TextFieldMode = TextFieldMode.DEFAULT,
  characterLimit: Int = Int.MAX_VALUE,
  onValueChange: (String) -> Unit,
) {
  var showDialog by remember { mutableStateOf(false) }

  if (showDialog) {
    AlertDialogInputText(
      title = title,
      value = value,
      mode = mode,
      characterLimit = characterLimit,
      onDismissRequest = { showDialog = false },
      onConfirm = {
        onValueChange(it)
        showDialog = false
      },
    )
  }

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.keyline_16),
    modifier = Modifier
      .clickable { showDialog = true }
      .padding(MaterialTheme.dimensions.keyline_16)
      .fillMaxWidth(),
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimensions.keyline_4),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
      )

      summary?.let {
        Text(
          text = summary,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    }

    value?.let {
      Spacer(modifier = Modifier.weight(1f))
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
