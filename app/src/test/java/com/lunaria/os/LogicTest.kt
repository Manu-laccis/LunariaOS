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
    @Test fun dividiInPagine() {
        assertEquals(listOf(listOf(1, 2), listOf(3)), Logic.pages(listOf(1, 2, 3), 2))
        assertEquals(listOf(emptyList<Int>()), Logic.pages(emptyList<Int>(), 8))
    }
    @Test fun aggiungeETogliealLaHome() {
        assertEquals(listOf("a", "b"), Logic.toggle(listOf("a"), "b"))
        assertEquals(emptyList<String>(), Logic.toggle(listOf("a"), "a"))
    }
}
