package com.vloik.strummeter.ui.meter

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.vloik.strummeter.R
import com.vloik.strummeter.ui.theme.NightSurface
import com.vloik.strummeter.ui.theme.StrumTheme

/** The items of the menu on the main screen. A new screen needs only a new item here. */
enum class MeterMenuItem(@StringRes val label: Int, @DrawableRes val icon: Int) {
    HISTORY(R.string.history, R.drawable.ic_history),
    HEALTH(R.string.battery_health, R.drawable.ic_battery_health),
    ALERTS(R.string.alerts, R.drawable.ic_notifications),
    LANGUAGE(R.string.language, R.drawable.ic_language),
}

/** The "more options" button with its menu. */
@Composable
fun MeterMenu(onItemClick: (MeterMenuItem) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val tint = StrumTheme.flag.primary
    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.more_options),
                tint = tint,
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = NightSurface) {
            MeterMenuItem.entries.forEach { item ->
                DropdownMenuItem(
                    text = { Text(stringResource(item.label)) },
                    leadingIcon = { Icon(painterResource(item.icon), contentDescription = null, tint = tint) },
                    onClick = {
                        expanded = false
                        onItemClick(item)
                    },
                )
            }
        }
    }
}
