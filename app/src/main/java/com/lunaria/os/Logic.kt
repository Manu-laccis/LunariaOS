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

    /** Aggiunge o toglie un'app dalla Home. */
    fun toggle(list: List<String>, pkg: String): List<String> = if (pkg in list) list - pkg else list + pkg

    fun matches(label: String, query: String): Boolean =
        label.contains(query.trim(), ignoreCase = true)

    /** Divide le app in pagine della Home; c'è sempre almeno una pagina. */
    fun <T> pages(items: List<T>, size: Int): List<List<T>> =
        items.chunked(size.coerceAtLeast(1)).ifEmpty { listOf(emptyList()) }
}
