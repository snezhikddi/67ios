package ru.zipply.ios.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.zipply.ios.util.Toggles

@Composable
fun ControlCenter(ctx: Context, onClose: () -> Unit) {
    var torch by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(0.6f) }

    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(0.45f)).clickable { onClose() },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp).padding(top = 40.dp)
                .background(Color.White.copy(0.14f), RoundedCornerShape(30.dp))
                .padding(16.dp)
                .clickable(enabled = false) {}
        ) {
            Text("Пункт управления", color = Color.White.copy(0.8f), fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))

            val row1 = listOf(
                Triple(Icons.Filled.Wifi, "Wi-Fi", { Toggles.open(ctx, android.provider.Settings.ACTION_WIFI_SETTINGS) }),
                Triple(Icons.Filled.Bluetooth, "Bluetooth", { Toggles.open(ctx, android.provider.Settings.ACTION_BLUETOOTH_SETTINGS) }),
                Triple(Icons.Filled.AirplanemodeActive, "Авиарежим", { Toggles.open(ctx, android.provider.Settings.ACTION_AIRPLANE_MODE_SETTINGS) }),
                Triple(Icons.Filled.Notifications, "Шторка", { Toggles.expandNotifications(ctx); onClose() })
            )
            TileRow(row1)

            Spacer(Modifier.height(12.dp))

            val row2 = listOf(
                Triple(Icons.Filled.FlashlightOn, "Фонарик", { torch = !torch; Toggles.torch(ctx) }),
                Triple(Icons.Filled.CameraAlt, "Камера", { Toggles.open(ctx, android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA) }),
                Triple(Icons.Filled.Alarm, "Будильник", { Toggles.open(ctx, android.provider.AlarmClock.ACTION_SHOW_ALARMS) }),
                Triple(Icons.Filled.Settings, "Настройки", { Toggles.open(ctx, android.provider.Settings.ACTION_SETTINGS) })
            )
            TileRow(row2)

            Spacer(Modifier.height(16.dp))

            Text("Яркость", color = Color.White.copy(0.8f), fontSize = 12.sp)
            androidx.compose.material3.Slider(
                value = brightness,
                onValueChange = {
                    brightness = it
                    Toggles.brightness(ctx, (it * 255).toInt().coerceIn(10, 255))
                }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                CircleBtn(Icons.Filled.VolumeDown) { Toggles.volume(ctx, false) }
                CircleBtn(Icons.Filled.VolumeUp) { Toggles.volume(ctx, true) }
                CircleBtn(Icons.Filled.Close) { onClose() }
            }
        }
    }
}

@Composable
private fun TileRow(items: List<Triple<ImageVector, String, () -> Unit>>) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { (icon, label, action) ->
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(58.dp).clip(CircleShape)
                            .background(Color.White.copy(0.2f)).clickable { action() },
                        contentAlignment = Alignment.Center
                    ) { Icon(icon, label, tint = Color.White) }
                    Text(label, color = Color.White.copy(0.85f), fontSize = 10.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun CircleBtn(icon: ImageVector, action: () -> Unit) {
    Box(
        Modifier.size(46.dp).clip(CircleShape).background(Color.White.copy(0.2f)).clickable { action() },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = Color.White) }
}
