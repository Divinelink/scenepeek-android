package com.divinelink.core.ui.dropdown

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import com.divinelink.core.designsystem.theme.dimensions
import com.divinelink.core.ui.TestTags
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.extension.format
import com.divinelink.core.ui.resources.core_ui_collapse
import com.divinelink.core.ui.resources.core_ui_expand
import com.divinelink.core.ui.resources.core_ui_loading
import com.divinelink.core.ui.resources.select_an_option
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> LceDropdownMenu(
  modifier: Modifier = Modifier,
  enabled: Boolean,
  options: List<T>,
  currentInstance: LCEState<T>,
  label: @Composable () -> Unit,
  displayText: @Composable (T) -> String,
  onUpdate: (T) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  val rotationState by animateFloatAsState(
    targetValue = if (expanded) 180f else 0f,
    animationSpec = tween(durationMillis = 300),
    label = "IconRotationAnimation",
  )

  ExposedDropdownMenuBox(
    modifier = modifier.animateContentSize(),
    expanded = expanded,
    onExpandedChange = { expanded = !expanded },
  ) {
    Crossfade(currentInstance) { state ->
      when (state) {
        is LCEState.Content -> OutlinedTextField(
          modifier = Modifier
            .fillMaxWidth()
            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
          readOnly = true,
          value = displayText(state.data),
          onValueChange = {},
          enabled = enabled,
          label = label,
          trailingIcon = {
            Icon(
              modifier = Modifier.rotate(rotationState),
              imageVector = Icons.Filled.ArrowDropDown,
              contentDescription = if (expanded) {
                stringResource(UiString.core_ui_collapse)
              } else {
                stringResource(UiString.core_ui_expand)
              },
            )
          },
        )

        LCEState.Error -> {
          // Optionally show error UI, or leave empty as before
        }

        LCEState.Idle -> OutlinedTextField(
          modifier = Modifier
            .fillMaxWidth()
            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
            .testTag(
              TestTags.Request.LOADING_DROPDOWN_MENU.format(currentInstance.toString()),
            ),
          readOnly = true,
          enabled = true,
          value = stringResource(UiString.select_an_option),
          onValueChange = {},
          label = label,
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
          trailingIcon = {
            Icon(
              modifier = Modifier.rotate(rotationState),
              imageVector = Icons.Filled.ArrowDropDown,
              contentDescription = if (expanded) {
                stringResource(UiString.core_ui_collapse)
              } else {
                stringResource(UiString.core_ui_expand)
              },
            )
          },
        )

        LCEState.Loading -> OutlinedTextField(
          modifier = Modifier
            .fillMaxWidth()
            .testTag(
              TestTags.Request.LOADING_DROPDOWN_MENU.format(
                currentInstance.toString(),
              ),
            ),
          readOnly = true,
          enabled = false,
          value = stringResource(UiString.core_ui_loading),
          onValueChange = {},
          label = label,
        )
      }
    }

    ExposedDropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
      options.forEach { selectionOption ->
        DropdownMenuItem(
          text = {
            Text(
              text = displayText(selectionOption),
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          onClick = {
            onUpdate(selectionOption)
            expanded = false
          },
          contentPadding = PaddingValues(
            horizontal = MaterialTheme.dimensions.keyline_16,
            vertical = MaterialTheme.dimensions.keyline_4,
          ),
        )
      }
    }
  }
}
