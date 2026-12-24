package com.lunaria.os

import org.junit.Assert.*
import org.junit.Test

class LogicTest {
    @Test fun aggiungeETogliealDock() {
        assertEquals(listOf("a"), Logic.toggleDock(emptyList(), "a"))
        assertEquals(emptyList<String>(), Logic.toggleDock(listOf("a"), "a"))
    }
    @Test fun dockPienoNonCambia() {
        val full = listOf("a", "b", "c", "d")
        assertEquals(full, Logic.toggleDock(full, "e"))
    }
    @Test fun ricercaIgnoraMaiuscole() {
        assertTrue(Logic.matches("Fotocamera", " foto "))
        assertFalse(Logic.matches("Note", "foto"))
    }
}
