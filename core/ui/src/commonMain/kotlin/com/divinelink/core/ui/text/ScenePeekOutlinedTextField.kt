package com.divinelink.core.ui.text

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun ScenePeekOutlinedTextField(
  modifier: Modifier = Modifier,
  mode: TextFieldMode = TextFieldMode.DEFAULT,
  label: String? = null,
  value: String?,
  onValueChange: (String) -> Unit,
  singleLine: Boolean = false,
  charLimit: Int = Int.MAX_VALUE,
  maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
  minLines: Int = 1,
) {
  val keyboardType = when (mode) {
    TextFieldMode.NUMBERS_ONLY -> KeyboardType.Number
    TextFieldMode.PASSWORD -> KeyboardType.Password
    else -> KeyboardType.Unspecified
  }

  when (mode) {
    TextFieldMode.DEFAULT,
    TextFieldMode.NUMBERS_ONLY,
      -> OutlinedTextField(
        modifier = modifier,
        label = { label?.let { Text(label) } },
        value = value ?: "",
        keyboardOptions = KeyboardOptions.Default.copy(
          keyboardType = keyboardType,
        ),
        onValueChange = { newValue ->
          if (newValue.length > charLimit) return@OutlinedTextField

          when (mode) {
            TextFieldMode.DEFAULT -> onValueChange(newValue)
            TextFieldMode.NUMBERS_ONLY -> {
              if (newValue.all { char -> char.isDigit() }) {
                onValueChange(newValue)
              }
            }
          }
        },
        singleLine = true,
        maxLines = maxLines,
        minLines = minLines,
      )

    TextFieldMode.PASSWORD -> Unit
//      OutlinedSecureTextField(
//      state = textFieldState,
//      keyboardOptions = KeyboardOptions.Default.copy(
//        keyboardType = keyboardType,
//      ),
//      modifier = modifier.fillMaxWidth(),
//    )
  }
}
