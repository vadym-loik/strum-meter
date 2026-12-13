package com.vloik.strummeter.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vloik.strummeter.R
import com.vloik.strummeter.ui.theme.StrumTheme

/**
 * The title of a screen. With [onBack], a back arrow comes before the title.
 * The pages have no back arrow, because the user swipes between them.
 */
@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)? = null) {
    // The same height with and without the arrow, so the titles of all pages are at the same place.
    Row(modifier = Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = StrumTheme.flag.primary,
                )
            }
        }
        Text(
            text = title,
            color = StrumTheme.flag.accent,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = if (onBack != null) 8.dp else 0.dp),
        )
    }
}
