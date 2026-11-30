package com.warwickbuilds.tasks.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DraftsTest {
    @Test fun typedTitleWins() {
        assertEquals("Buy milk", Drafts.resolveTitle("  Buy milk ", "- [ ] eggs", "Old"))
    }

    @Test fun emptyTitleUsesFirstDescriptionLine() {
        assertEquals("eggs", Drafts.resolveTitle("", "\n\n- [ ] eggs\n- [ ] bread"))
        assertEquals("Shopping list", Drafts.resolveTitle(" ", "## **Shopping** list"))
        assertEquals("call Sam", Drafts.resolveTitle("", "1. call Sam"))
        assertEquals("quoted", Drafts.resolveTitle("", "> quoted"))
    }

    @Test fun emptyTitleAndDescriptionKeepsThePreviousTitle() {
        assertEquals("Old", Drafts.resolveTitle("", "  \n", "Old"))
        assertNull(Drafts.resolveTitle("", "", null))
        assertNull(Drafts.resolveTitle("", "", " "))
    }

    @Test fun longLinesAreCut() {
        val title = Drafts.fallbackTitle("a".repeat(100))!!
        assertEquals(60, title.length)
        assertEquals('…', title.last())
    }
}
