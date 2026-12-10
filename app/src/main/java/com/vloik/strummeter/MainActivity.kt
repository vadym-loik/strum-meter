package com.vloik.strummeter

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vloik.strummeter.data.AndroidBatteryRepository
import com.vloik.strummeter.language.LanguageDialog
import com.vloik.strummeter.language.applyAppLanguage
import com.vloik.strummeter.language.currentAppLanguage
import com.vloik.strummeter.ui.meter.MeterScreen
import com.vloik.strummeter.ui.meter.MeterViewModel
import com.vloik.strummeter.ui.theme.StrumTheme

// AppCompatActivity, not ComponentActivity: AppCompat applies the in-app language on Android 8-12.
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val factory = viewModelFactory {
            initializer { MeterViewModel(AndroidBatteryRepository(applicationContext)) }
        }
        setContent {
            StrumTheme {
                val meterViewModel: MeterViewModel = viewModel(factory = factory)
                val state by meterViewModel.uiState.collectAsStateWithLifecycle()
                var showLanguageDialog by remember { mutableStateOf(false) }

                MeterScreen(state, onLanguageClick = { showLanguageDialog = true })

                if (showLanguageDialog) {
                    LanguageDialog(
                        selected = currentAppLanguage(),
                        onSelect = { language ->
                            showLanguageDialog = false
                            applyAppLanguage(language)
                        },
                        onDismiss = { showLanguageDialog = false },
                    )
                }
            }
        }
    }
}
