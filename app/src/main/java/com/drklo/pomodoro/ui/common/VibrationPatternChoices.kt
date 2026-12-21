package com.drklo.pomodoro.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.drklo.pomodoro.R
import com.drklo.pomodoro.data.model.VibrationPattern

@StringRes
private fun VibrationPattern.optionLabel(): Int = when (this) {
    VibrationPattern.SHORT -> R.string.vibration_short
    VibrationPattern.MEDIUM -> R.string.vibration_medium
    VibrationPattern.LONG -> R.string.vibration_long
    VibrationPattern.CALL -> R.string.vibration_call
}

/** Full-width radio rows remain readable on narrow displays and with large system fonts. */
@Composable
fun VibrationPatternChoices(
    selected: VibrationPattern,
    onSelect: (VibrationPattern) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().selectableGroup()) {
        VibrationPattern.entries.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = option == selected,
                        role = Role.RadioButton,
                        onClick = { onSelect(option) }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = option == selected, onClick = null)
                Text(
                    text = stringResource(option.optionLabel()),
                    modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
                )
            }
        }
    }
}
