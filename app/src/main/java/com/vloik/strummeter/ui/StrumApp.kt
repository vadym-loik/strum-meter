package com.vloik.strummeter.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vloik.strummeter.ui.history.HistoryViewModel
import com.vloik.strummeter.ui.history.SessionScreen
import com.vloik.strummeter.ui.meter.MeterViewModel
import kotlinx.coroutines.launch

/** The levels of the app: the swipeable pages, and a charging session on top of them. */
sealed interface Screen {
    data object Pages : Screen
    data class Session(val id: Long) : Screen
}

/** Saves the back stack as text, so it survives a screen rotation, a language change, and a process restart. */
private val BackStackSaver = listSaver<SnapshotStateList<Screen>, String>(
    save = { stack -> stack.map { it.toKey() } },
    restore = { keys -> keys.map(::screenFromKey).toMutableStateList() },
)

private const val PAGES_KEY = "pages"
private const val SESSION_PREFIX = "session:"

private fun Screen.toKey(): String = when (this) {
    Screen.Pages -> PAGES_KEY
    is Screen.Session -> "$SESSION_PREFIX$id"
}

private fun screenFromKey(key: String): Screen = when {
    key == PAGES_KEY -> Screen.Pages
    key.startsWith(SESSION_PREFIX) -> Screen.Session(key.removePrefix(SESSION_PREFIX).toLong())
    else -> error("Unknown screen key: $key")
}

/**
 * The app. The last screen in the back stack is on the display.
 * Back closes a session. On the pages, Back goes to the first page, and on the first page it closes the app.
 */
@Composable
fun StrumApp(factory: ViewModelProvider.Factory) {
    val backStack = rememberSaveable(saver = BackStackSaver) { mutableStateListOf<Screen>(Screen.Pages) }
    val pagerState = rememberPagerState { AppPage.entries.size }
    // Keeps the saved state of the pages (for example the scroll position of the history) while a session is open.
    val stateHolder = rememberSaveableStateHolder()
    val scope = rememberCoroutineScope()

    val back: () -> Unit = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
    BackHandler(enabled = backStack.size > 1, onBack = back)
    BackHandler(enabled = backStack.size == 1 && pagerState.currentPage != 0) {
        scope.launch { pagerState.animateScrollToPage(0) }
    }

    // Collected on all screens, so the graph history stays when the user is on another page.
    val meterViewModel: MeterViewModel = viewModel(factory = factory)
    val meterState by meterViewModel.uiState.collectAsStateWithLifecycle()

    when (val screen = backStack.last()) {
        Screen.Pages -> stateHolder.SaveableStateProvider(PAGES_KEY) {
            AppPages(
                pagerState = pagerState,
                factory = factory,
                meterState = meterState,
                onSessionClick = { backStack.add(Screen.Session(it)) },
            )
        }

        is Screen.Session -> {
            val historyViewModel: HistoryViewModel = viewModel(factory = factory)
            val detail by remember(screen.id) { historyViewModel.session(screen.id) }.collectAsStateWithLifecycle(null)
            SessionScreen(detail, onBack = back)
        }
    }
}
