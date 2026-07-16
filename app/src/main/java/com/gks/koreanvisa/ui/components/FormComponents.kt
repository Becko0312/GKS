package com.gks.koreanvisa.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.OutlinedButton
import com.gks.koreanvisa.core.model.Bilingual
import com.gks.koreanvisa.core.model.YesNo

/** Bilingual label rendered above a field: English (emphasised) with the Korean underneath. */
@Composable
fun FieldLabel(en: String, ko: String, required: Boolean = false) {
    Column(modifier = Modifier.padding(bottom = 4.dp)) {
        Text(
            text = if (required) "$en *" else en,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = ko,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A free-text field with a bilingual label. */
@Composable
fun BilingualTextField(
    en: String,
    ko: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        FieldLabel(en, ko, required)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        )
    }
}

/**
 * A date field. Kept as a validated text input (placeholder yyyy/mm/dd) so it works identically
 * across all supported API levels without a platform date-picker dependency.
 */
@Composable
fun DateField(
    en: String,
    ko: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = false,
) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        FieldLabel("$en (yyyy/mm/dd)", ko, required)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("yyyy/mm/dd") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
    }
}

/** Single-choice group over any bilingual enum, rendered as radio rows. */
@Composable
fun <T> BilingualRadioGroup(
    en: String,
    ko: String,
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    required: Boolean = false,
) where T : Bilingual {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).selectableGroup()) {
        FieldLabel(en, ko, required)
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = option == selected,
                        onClick = { onSelect(option) },
                        role = Role.RadioButton,
                    )
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = option == selected, onClick = null)
                Text(
                    text = "${option.en} / ${option.ko}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

/** The recurring "아니요 No / 예 Yes" toggle. */
@Composable
fun YesNoField(
    en: String,
    ko: String,
    selected: YesNo?,
    onSelect: (YesNo) -> Unit,
    required: Boolean = false,
) {
    BilingualRadioGroup(
        en = en,
        ko = ko,
        options = YesNo.entries,
        selected = selected,
        onSelect = onSelect,
        required = required,
    )
}

/** Renders [content] only when [visible] – used for the form's "If Yes / If Other" detail blocks. */
@Composable
fun ConditionalDetail(visible: Boolean, content: @Composable () -> Unit) {
    if (visible) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 4.dp)) {
            content()
        }
    }
}

/**
 * A generic add/remove list editor. [items] is the current list; [render] draws one entry's fields
 * and receives an updater for that entry; [newItem] provides a blank entry for the "Add" button.
 */
@Composable
fun <T> RepeatableList(
    en: String,
    ko: String,
    items: List<T>,
    newItem: () -> T,
    onChange: (List<T>) -> Unit,
    render: @Composable (index: Int, item: T, update: (T) -> Unit) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        FieldLabel(en, ko)
        items.forEachIndexed { index, item ->
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("#${index + 1}", style = MaterialTheme.typography.labelLarge)
                    TextButton(onClick = { onChange(items.toMutableList().also { it.removeAt(index) }) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove")
                        Text("Remove")
                    }
                }
                render(index, item) { updated ->
                    onChange(items.toMutableList().also { it[index] = updated })
                }
                HorizontalDivider()
            }
        }
        OutlinedButton(onClick = { onChange(items + newItem()) }) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text("Add")
        }
    }
}
