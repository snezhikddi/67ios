package ru.zipply.ios

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import ru.zipply.ios.ui.HomeScreen
import ru.zipply.ios.util.Prefs

class MainActivity : ComponentActivity() {

    private val overlayLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Settings.canDrawOverlays(this)) startControlCenter()
        }

    private val notifLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = Prefs(this)

        if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)

        setContent {
            HomeScreen(
                ctx = this,
                prefs = prefs,
                onSettings = { openHomeSettings() },
                onControlCenter = ::openControlCenter
            )
        }
    }

    private fun openControlCenter() {
        if (Settings.canDrawOverlays(this)) startControlCenter()
        else overlayLauncher.launch(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        )
    }

    private fun startControlCenter() {
        startForegroundService(Intent(this, ControlCenterService::class.java))
    }

    private fun openHomeSettings() {
        runCatching {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }.onFailure {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }
}
