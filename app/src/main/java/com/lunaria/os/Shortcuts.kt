package com.lunaria.os

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Quali app stanno nel dock e sulla Home; le scelte restano salvate. */
class Shortcuts(private val context: Context, private val prefs: SharedPreferences) {
    private var savedDock by mutableStateOf(read("dock"))
    private var savedHome by mutableStateOf(read("home"))

    // Finché l'utente non sceglie, si usano le app principali del telefono.
    private val defaultDock by lazy {
        find(Intent(Intent.ACTION_DIAL), category(Intent.CATEGORY_APP_MESSAGING),
            category(Intent.CATEGORY_APP_BROWSER), Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
    }
    private val defaultHome by lazy {
        find(category(Intent.CATEGORY_APP_GALLERY), Intent(Settings.ACTION_SETTINGS),
            Intent(AlarmClock.ACTION_SHOW_ALARMS), category(Intent.CATEGORY_APP_CALENDAR))
    }

    val dock: List<String> get() = savedDock ?: defaultDock
    val home: List<String> get() = savedHome ?: defaultHome

    fun toggleDock(pkg: String) {
        savedDock = Logic.toggleDock(dock, pkg).also { save("dock", it) }
    }

    fun toggleHome(pkg: String) {
        savedHome = Logic.toggle(home, pkg).also { save("home", it) }
    }

    private fun category(name: String) = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, name)

    private fun find(vararg intents: Intent): List<String> = intents.mapNotNull { intent ->
        val pm = context.packageManager
        // "android" è il selettore di sistema: significa che non c'è un'app predefinita.
        pm.resolveActivity(intent, 0)?.activityInfo?.packageName?.takeIf { it != "android" }
            ?: pm.queryIntentActivities(intent, 0).firstOrNull()?.activityInfo?.packageName
    }.distinct()

    private fun read(key: String) = prefs.getString(key, null)?.split(",")?.filter { it.isNotEmpty() }
    private fun save(key: String, list: List<String>) = prefs.edit().putString(key, list.joinToString(",")).apply()
}
