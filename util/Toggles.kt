package ru.zipply.ios.util

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.provider.Settings
import android.widget.Toast

object Toggles {
    private var torchOn = false

    fun torch(ctx: Context) {
        val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val id = cm.cameraIdList.firstOrNull {
            cm.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return
        runCatching {
            torchOn = !torchOn
            cm.setTorchMode(id, torchOn)
        }
    }

    fun brightness(ctx: Context, value: Int) {
        runCatching {
            Settings.System.putInt(ctx.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
        }.onFailure {
            Toast.makeText(ctx, "Разрешите изменение настроек", Toast.LENGTH_SHORT).show()
            ctx.startActivity(
                Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun volume(ctx: Context, up: Boolean) {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            if (up) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
            AudioManager.FLAG_SHOW_UI
        )
    }

    fun expandNotifications(ctx: Context) {
        val ok = runCatching {
            Runtime.getRuntime().exec(arrayOf("service", "call", "statusbar", "1")).waitFor() == 0
        }.getOrDefault(false)
        if (!ok) Toast.makeText(ctx, "Шторка недоступна", Toast.LENGTH_SHORT).show()
    }

    fun open(ctx: Context, action: String) {
        runCatching { ctx.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}
