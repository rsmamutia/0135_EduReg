package com.example.edureg

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.edureg.repositori.EduRegFirebaseMessagingService
import com.example.edureg.ui.theme.EduRegTheme
import com.example.edureg.view.controllNavigasi.EduRegApp

class MainActivity : ComponentActivity() {

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            EduRegFirebaseMessagingService.syncCurrentToken(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        EduRegFirebaseMessagingService.ensureChannel(this)
        requestNotificationPermissionAndSyncFcm()
        setContent {
            EduRegTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    EduRegApp()
                }
            }
        }
    }

    private fun requestNotificationPermissionAndSyncFcm() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                EduRegFirebaseMessagingService.syncCurrentToken(this)
            } else {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            EduRegFirebaseMessagingService.syncCurrentToken(this)
        }
    }
}
