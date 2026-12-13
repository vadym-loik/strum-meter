package com.vloik.strummeter.ui.health

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import com.vloik.strummeter.R
import com.vloik.strummeter.data.DESIGN_CAPACITY_RANGE_MAH
import com.vloik.strummeter.ui.theme.NightSurface
import com.vloik.strummeter.ui.theme.StrumTheme

/** Lets the user type the design capacity. [onSave] gets null when the field is empty. */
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
