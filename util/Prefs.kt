package ru.zipply.ios.util

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("launcher", Context.MODE_PRIVATE)

    var cols: Int
        get() = sp.getInt("cols", 4)
        set(v) = sp.edit().putInt("cols", v).apply()

    var rows: Int
        get() = sp.getInt("rows", 6)
        set(v) = sp.edit().putInt("rows", v).apply()

    var labels: Boolean
        get() = sp.getBoolean("labels", true)
        set(v) = sp.edit().putBoolean("labels", v).apply()

    var dock: Set<String>
        get() = sp.getStringSet("dock", emptySet()) ?: emptySet()
        set(v) = sp.edit().putStringSet("dock", v).apply()
}
