package com.vloik.strummeter.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted

/** The size of the tap area around each dot. */
private val DotTouchSize = 40.dp

/**
 * A row of dots, one for each page. The dot of the current page is larger and has the flag color.
 * A tap on a dot opens its page. Screen readers read the page titles.
 */
@Composable
fun PageIndicator(
    pageTitles: List<String>,
    currentPage: Int,
    onPageClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.Center) {
        pageTitles.forEachIndexed { index, title ->
            val selected = index == currentPage
            Box(
                modifier = Modifier
                    .size(DotTouchSize)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onPageClick(index) })
                    .semantics { contentDescription = title },
                contentAlignment = Alignment.Center,
            ) {
                val dotSize by animateDpAsState(if (selected) 10.dp else 7.dp, label = "dot size")
                val dotColor by animateColorAsState(
                    if (selected) StrumTheme.flag.accent else TextMuted.copy(alpha = 0.5f),
                    label = "dot color",
                )
                Box(Modifier.size(dotSize).background(dotColor, CircleShape))
            }
        }
    }
}
