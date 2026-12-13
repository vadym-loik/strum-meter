package com.vloik.strummeter.ui.health

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vloik.strummeter.R
import com.vloik.strummeter.data.DESIGN_CAPACITY_RANGE_MAH
import com.vloik.strummeter.ui.theme.NightSurface
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted
import com.vloik.strummeter.ui.theme.TextPrimary

/**
 * Lets the user type the design capacity, with an instruction and examples of popular phones.
 * [onSave] gets null when the field is empty.
 */
@Composable
fun DesignCapacityDialog(
    initialMah: Int?,
    onSave: (Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(initialMah?.toString().orEmpty()) }
    var showError by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightSurface,
        title = { Text(stringResource(R.string.design_capacity), color = StrumTheme.flag.accent) },
        text = {
            // The list can be longer than a small screen, so the content scrolls.
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.design_capacity_instruction), color = TextMuted)
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        // The number keyboard also has "-", "," and ".", but a capacity has digits only.
                        text = it.filter(Char::isDigit)
                        showError = false
                    },
                    singleLine = true,
                    suffix = { Text("mAh") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = showError,
                    supportingText = {
                        val message = if (showError) {
                            stringResource(
                                R.string.design_capacity_error,
                                DESIGN_CAPACITY_RANGE_MAH.first,
                                DESIGN_CAPACITY_RANGE_MAH.last,
                            )
                        } else {
                            stringResource(R.string.design_capacity_hint)
                        }
                        Text(message)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                PopularPhoneList(onSelect = {
                    text = it.toString()
                    showError = false
                })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when (val input = parseCapacityInput(text)) {
                        CapacityInput.Empty -> onSave(null)
                        is CapacityInput.Valid -> onSave(input.mah)
                        CapacityInput.Invalid -> showError = true
                    }
                },
            ) {
                Text(stringResource(R.string.save), color = StrumTheme.flag.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = StrumTheme.flag.primary) }
        },
    )
}

/** A tap on a phone puts its capacity in the field. */
@Composable
private fun PopularPhoneList(onSelect: (Int) -> Unit) {
    Column {
        Text(
            stringResource(R.string.popular_phones),
            color = TextMuted,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        POPULAR_PHONES.forEach { phone ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = { onSelect(phone.typicalMah) })
                    .padding(vertical = 8.dp),
            ) {
                Text(phone.name, color = TextPrimary, modifier = Modifier.weight(1f))
                Text("${phone.typicalMah} mAh", color = StrumTheme.flag.accent)
            }
        }
    }
}
