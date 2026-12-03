package ru.zipply.ios

import android.app.Application
import android.content.Intent
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

class ZipplyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val def = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            val sw = StringWriter()
            e.printStackTrace(PrintWriter(sw))
            val report = buildString {
                append("Android ").append(Build.VERSION.SDK_INT).append(" / ").append(Build.MODEL).append("\n\n")
                append(sw.toString())
            }
            runCatching { File(filesDir, "crash.txt").writeText(report) }
            runCatching {
                startActivity(
                    Intent(this, CrashActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        .putExtra("trace", report)
                )
            }
            def?.uncaughtException(t, e)
        }
    }
}
