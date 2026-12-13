package com.vloik.strummeter.language

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.vloik.strummeter.R
import com.vloik.strummeter.ui.components.NeonCard
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted
import com.vloik.strummeter.ui.theme.TextPrimary

/** The app languages as a list of radio buttons in a card. A tap applies the language at once. */
@Composable
fun LanguageList(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    NeonCard(modifier = modifier) {
        Column(Modifier.selectableGroup()) {
            AppLanguage.entries.forEach { language ->
                LanguageRow(language, isSelected = language == selected, onClick = { onSelect(language) })
            }
        }
    }
}

@Composable
private fun LanguageRow(language: AppLanguage, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = isSelected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = StrumTheme.flag.accent, unselectedColor = TextMuted),
        )
        Text(
            text = language.nativeName ?: stringResource(R.string.system_default),
            // A card is not a Material surface, so the text needs its own color.
            color = TextPrimary,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}
