package com.mx.mondra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mx.mondra.settings.ThemeMode
import com.mx.mondra.settings.userPreferencesRepository
import com.mx.mondra.tuner.ui.SettingsScreen
import com.mx.mondra.tuner.ui.TunerScreen
import com.mx.mondra.tuner.ui.TunerViewModel
import com.mx.mondra.ui.theme.MondraTheme
import kotlinx.coroutines.launch

sealed class AppScreen {
    object Tuner : AppScreen()
    object Settings : AppScreen()
}

class MainActivity : ComponentActivity() {

    private lateinit var tunerViewModel: TunerViewModel

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            tunerViewModel.onPermissionGranted()
        } else {
            tunerViewModel.onPermissionDenied()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            tunerViewModel = viewModel()
            val themeMode by applicationContext.userPreferencesRepository.themeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.DEFAULT)

            MondraTheme(themeMode = themeMode) {
                val tunerState by tunerViewModel.state.collectAsStateWithLifecycle()
                var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Tuner) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (currentScreen) {
                        is AppScreen.Tuner -> TunerScreen(
                            state = tunerState,
                            onOpenSettings = { openAppSettings() },
                            onNavigateToSettings = { currentScreen = AppScreen.Settings },
                            hapticEvents = tunerViewModel.hapticEvents,
                            modifier = Modifier.padding(innerPadding)
                        )
                        is AppScreen.Settings -> SettingsScreen(
                            currentTheme = themeMode,
                            onThemeSelected = { mode ->
                                lifecycleScope.launch {
                                    applicationContext.userPreferencesRepository.setThemeMode(mode)
                                }
                            },
                            onBack = { currentScreen = AppScreen.Tuner },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
        requestPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
    }

    private fun openAppSettings() {
        val intent = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }
}
