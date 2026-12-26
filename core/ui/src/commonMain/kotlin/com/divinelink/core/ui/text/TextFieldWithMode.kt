package com.divinelink.core.ui.text

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType

enum class TextFieldMode {
  DEFAULT,
  NUMBERS_ONLY,
  PASSWORD,
}

@Composable
fun TextFieldWithMode(
  modifier: Modifier = Modifier,
  focus: Boolean = true,
  mode: TextFieldMode,
  characterLimit: Int = Int.MAX_VALUE,
  textFieldState: TextFieldState,
) {
  val focusRequester = remember { FocusRequester() }

  val keyboardType = when (mode) {
    TextFieldMode.NUMBERS_ONLY -> KeyboardType.Number
    TextFieldMode.PASSWORD -> KeyboardType.Password
    else -> KeyboardType.Text
  }

  LaunchedEffect(focus) {
    if (focus) {
      focusRequester.requestFocus()
    }
  }

  when (mode) {
    TextFieldMode.DEFAULT,
    TextFieldMode.NUMBERS_ONLY,
      -> {
      TextField(
        state = textFieldState,
        inputTransformation = when (mode) {
          TextFieldMode.DEFAULT -> null
          TextFieldMode.NUMBERS_ONLY -> DigitOnlyInputTransformation(limit = characterLimit)
        },
        keyboardOptions = KeyboardOptions.Default.copy(
          keyboardType = keyboardType,
        ),
        modifier = modifier
          .fillMaxWidth()
          .focusRequester(focusRequester),
      )
    }

    TextFieldMode.PASSWORD -> SecureTextField(
      state = textFieldState,
      keyboardOptions = KeyboardOptions.Default.copy(
        keyboardType = keyboardType,
      ),
      modifier = modifier.fillMaxWidth(),
    )
  }
}

private class DigitOnlyInputTransformation(
  val limit: Int = Int.MAX_VALUE,
) : InputTransformation {
  override fun TextFieldBuffer.transformInput() {
    val currentText = asCharSequence()
    val isValid = currentText.all { it.isDigit() } && currentText.length <= limit

    if (!isValid) {
      revertAllChanges()
    }
  }
}
