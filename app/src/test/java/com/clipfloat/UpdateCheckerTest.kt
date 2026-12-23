package com.clipfloat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun versionComparisonWorksAcrossMajorMinorPatch() {
        assertTrue(UpdateChecker.isRemoteNewer("1.0", "1.1"))
        assertTrue(UpdateChecker.isRemoteNewer("1.0", "1.0.1"))
        assertTrue(UpdateChecker.isRemoteNewer("1.9", "2.0"))
        assertFalse(UpdateChecker.isRemoteNewer("1.0", "1.0"))
        assertFalse(UpdateChecker.isRemoteNewer("1.1", "1.0"))
    }

    @Test
    fun sanitizeVersionForFilenameBlocksPathTraversal() {
        assertEquals("1.0", UpdateChecker.sanitizeVersionForFilename("1.0"))
        val sanitized = UpdateChecker.sanitizeVersionForFilename("../../etc/passwd")
        assertFalse(sanitized.contains('/'))
        assertFalse(sanitized.contains(".."))
    }

    @Test
    fun trustedGitHubAndHttpsUrlChecks() {
        assertTrue(UpdateChecker.isTrustedGitHubUrl("https://github.com/amsi72/ClipFloat/releases/download/v1.0/ClipFloat-v1.0.apk"))
        assertTrue(UpdateChecker.isTrustedGitHubUrl("https://objects.githubusercontent.com/some/path.apk"))
        assertFalse(UpdateChecker.isTrustedGitHubUrl("http://github.com/amsi72/ClipFloat/releases/download/v1.0/ClipFloat-v1.0.apk"))
        assertFalse(UpdateChecker.isTrustedGitHubUrl("https://evil.example.com/ClipFloat.apk"))
        assertFalse(UpdateChecker.isHttpsUrl("http://example.com/file.apk"))
        assertTrue(UpdateChecker.isHttpsUrl("https://example.com/file.apk"))
    }

    @Test
    fun parseChangelogMarkdownExtractsVersionsAndNotes() {
        val sample = """
            # Histórico de Versões

            ## v1.0
            - Lançamento inicial do ClipFloat.
            - Pin de fixação, edição e persistência local.
        """.trimIndent()

        val parsed = UpdateChecker.parseChangelogMarkdown(sample)
        assertEquals(1, parsed.size)
        assertEquals("v1.0", parsed[0].version)
        assertEquals(2, parsed[0].notes.size)
    }
}
