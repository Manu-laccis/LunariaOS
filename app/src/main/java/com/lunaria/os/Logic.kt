package com.lunaria.os

/** Logica pura, senza Android, verificata dai test. */
object Logic {
    const val DOCK_SIZE = 4

    /** Toglie l'app dal dock se c'è, altrimenti la aggiunge se c'è posto. */
    fun toggleDock(dock: List<String>, pkg: String): List<String> = when {
        pkg in dock -> dock - pkg
        dock.size < DOCK_SIZE -> dock + pkg
        else -> dock
    }

    fun matches(label: String, query: String): Boolean =
        label.contains(query.trim(), ignoreCase = true)
}
