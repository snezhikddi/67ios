package ru.zipply.ios

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File

class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val trace = intent.getStringExtra("trace")
            ?: runCatching { File(filesDir, "crash.txt").readText() }.getOrDefault("нет данных")

        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 64, 32, 32) }
        box.addView(TextView(this).apply { text = "Приложение упало"; textSize = 22f })
        box.addView(Button(this).apply {
            text = "Скопировать текст ошибки"
            setOnClickListener {
                getSystemService(ClipboardManager::class.java)
                    .setPrimaryClip(ClipData.newPlainText("crash", trace))
                finish()
            }
        })
        box.addView(Button(this).apply { text = "Закрыть"; setOnClickListener { finish() } })
        box.addView(TextView(this).apply { text = trace; textSize = 11f })
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
