package com.mx.mondra

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mx.mondra.tuner.ui.TunerScreen
import com.mx.mondra.tuner.ui.TunerViewModel
import com.mx.mondra.ui.theme.MondraTheme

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
            MondraTheme {
                tunerViewModel = viewModel()
                val state by tunerViewModel.state.collectAsState()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TunerScreen(
                        state = state,
                        onOpenSettings = { openAppSettings() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
        requestPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
    }

    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }
}
