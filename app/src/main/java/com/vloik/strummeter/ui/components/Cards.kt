package com.vloik.strummeter.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vloik.strummeter.ui.theme.NightSurface
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted

private val CardShape = RoundedCornerShape(20.dp)

/** The text for a value that is not available. */
const val NO_VALUE = "—"

/** A dark card with a thin neon border. With [onClick], the whole card reacts to a tap. */
@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    accent: Color = StrumTheme.flag.primary,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            // The clip keeps the tap ripple inside the round corners.
            .clip(CardShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .background(NightSurface, CardShape)
            .border(1.dp, accent.copy(alpha = 0.4f), CardShape)
            .padding(16.dp),
        content = content,
    )
}

/** A card with a small label and a large value. */
@Composable
fun StatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    NeonCard(accent = accent, modifier = modifier) {
        Text(label, color = TextMuted, style = MaterialTheme.typography.labelMedium)
        Text(value, color = accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}
