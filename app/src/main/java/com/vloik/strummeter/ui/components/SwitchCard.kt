package com.vloik.strummeter.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextPrimary

/** A card with a label and a switch. The whole row reacts to a tap, not only the small switch. */
@Composable
fun SwitchCard(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    NeonCard(accent = StrumTheme.flag.accent) {
        Row(
            modifier = Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = label, color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}
