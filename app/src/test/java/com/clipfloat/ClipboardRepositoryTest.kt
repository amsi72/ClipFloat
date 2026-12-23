package com.clipfloat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardRepositoryTest {

    @Test
    fun addOrPromoteDeduplicatesAndPreservesPinnedState() {
        val initial = listOf(
            ClipItem(id = "1", text = "Alpha", pinned = true, createdAt = 100L, updatedAt = 100L),
            ClipItem(id = "2", text = "Beta", pinned = false, createdAt = 200L, updatedAt = 200L)
        )
        val afterDup = ClipboardRepository.addOrPromote(initial, "Alpha", pinned = false, now = 300L)
        assertEquals(2, afterDup.size)
        assertEquals("1", afterDup[0].id)
        assertTrue(afterDup[0].pinned)
        assertEquals(300L, afterDup[0].updatedAt)
    }

    @Test
    fun pinnedItemsAlwaysStayAboveUnpinnedAndSurviveClearUnpinned() {
        var list = emptyList<ClipItem>()
        list = ClipboardRepository.addOrPromote(list, "Item 1", pinned = false, now = 100L)
        list = ClipboardRepository.addOrPromote(list, "Item 2", pinned = true, now = 150L)
        list = ClipboardRepository.addOrPromote(list, "Item 3", pinned = false, now = 200L)

        assertEquals("Item 2", list[0].text)
        assertTrue(list[0].pinned)
        assertEquals("Item 3", list[1].text)
        assertEquals("Item 1", list[2].text)

        val cleared = ClipboardRepository.clearUnpinned(list)
        assertEquals(1, cleared.size)
        assertEquals("Item 2", cleared[0].text)
        assertTrue(cleared[0].pinned)
    }

    @Test
    fun editTogglePinAndDeleteWorkCorrectly() {
        val item = ClipItem(id = "a", text = "Original", pinned = false, createdAt = 10L, updatedAt = 10L)
        val edited = ClipboardRepository.updateItem(listOf(item), "a", "Updated", pinned = true, now = 20L)
        assertEquals("Updated", edited[0].text)
        assertTrue(edited[0].pinned)

        val unpinned = ClipboardRepository.togglePin(edited, "a", now = 30L)
        assertFalse(unpinned[0].pinned)

        val deleted = ClipboardRepository.deleteItem(unpinned, "a")
        assertTrue(deleted.isEmpty())
    }

    @Test
    fun jsonRoundTripPreservesAllFields() {
        val original = listOf(
            ClipItem(id = "p1", text = "Linha 1\nLinha 2", pinned = true, locked = true, createdAt = 1000L, updatedAt = 2000L),
            ClipItem(id = "u1", text = "Texto simples", pinned = false, locked = false, createdAt = 1500L, updatedAt = 1500L)
        )
        val json = ClipboardRepository.serializeJson(original)
        val restored = ClipboardRepository.deserializeJson(json)
        assertEquals(original, restored)
    }

    @Test
    fun toggleLockUpdatesItemProtectionState() {
        val item = ClipItem(id = "sec1", text = "Senha banco", pinned = false, locked = false, createdAt = 10L, updatedAt = 10L)
        val locked = ClipboardRepository.toggleLock(listOf(item), "sec1", now = 20L)
        assertTrue(locked[0].locked)
        val unlocked = ClipboardRepository.toggleLock(locked, "sec1", now = 30L)
        assertFalse(unlocked[0].locked)
    }
}
