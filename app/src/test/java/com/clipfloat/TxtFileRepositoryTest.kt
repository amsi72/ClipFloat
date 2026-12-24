package com.clipfloat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TxtFileRepositoryTest {

    @Test
    fun normalizeFileNameAppendsTxtAndSanitizesTraversal() {
        assertEquals("lista.txt", TxtFileRepository.normalizeFileName("lista"))
        assertEquals("lista.txt", TxtFileRepository.normalizeFileName("lista.txt"))
        assertEquals("lista.txt", TxtFileRepository.normalizeFileName("lista.TXT"))
        assertEquals("nota.txt", TxtFileRepository.normalizeFileName("   "))

        val unsafe = TxtFileRepository.normalizeFileName("../../segredo/teste:1?.txt")
        assertFalse(unsafe.contains('/'))
        assertFalse(unsafe.contains('\\'))
        assertFalse(unsafe.contains(".."))
        assertTrue(unsafe.endsWith(".txt"))
    }
}
