package com.divinelink.feature.settings.components

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.resources.core_ui_cancel
import com.divinelink.core.ui.resources.core_ui_okay
import com.divinelink.core.ui.text.TextFieldMode
import com.divinelink.core.ui.text.TextFieldWithMode
import org.jetbrains.compose.resources.stringResource

@Composable
fun AlertDialogInputText(
  title: String,
  value: String?,
  mode: TextFieldMode,
  characterLimit: Int,
  onDismissRequest: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  val textFieldState = rememberTextFieldState(
    initialText = value ?: "",
    initialSelection = TextRange(0, value?.length ?: 0),
  )

  AlertDialog(
    onDismissRequest = { onDismissRequest() },
    dismissButton = {
      TextButton(
        onClick = { onDismissRequest() },
        content = {
          Text(stringResource(UiString.core_ui_cancel))
        },
      )

    },
    confirmButton = {
      TextButton(
        onClick = { onConfirm(textFieldState.text.toString()) },
        content = {
          Text(stringResource(UiString.core_ui_okay))
        },
      )
    },
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      TextFieldWithMode(
        modifier = Modifier,
        mode = mode,
        characterLimit = characterLimit,
        textFieldState = textFieldState,
      )
    },
  )
}
