package com.clipfloat

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Immutable
import java.io.ByteArrayOutputStream
import java.io.File

@Immutable
data class LocalTxtFile(
    val name: String,
    val lastModified: Long,
    val sizeBytes: Long
)

@Immutable
data class ExternalTxtDocument(
    val uriString: String,
    val displayName: String,
    val content: String
)

object TxtFileRepository {
    private const val TXT_DIR_NAME = "txt_notes"
    private const val MAX_TXT_SIZE_BYTES = 2 * 1024 * 1024

    private fun notesDir(context: Context): File {
        return File(context.filesDir, TXT_DIR_NAME).apply { mkdirs() }
    }

    internal fun normalizeFileName(raw: String, fallbackBase: String = "nota"): String {
        val cleaned = raw.trim()
            .replace(Regex("""[/\\:*?"<>|]"""), "_")
            .replace("..", "_")
            .trim('.', ' ', '_')
        val base = cleaned.ifBlank { fallbackBase }
        return if (base.endsWith(".txt", ignoreCase = true)) {
            base.dropLast(4).ifBlank { fallbackBase } + ".txt"
        } else {
            "$base.txt"
        }
    }

    private fun resolveSafeLocalFile(context: Context, fileName: String): File? {
        return try {
            val dir = notesDir(context)
            val safeName = normalizeFileName(fileName)
            val candidate = File(dir, safeName)
            val dirCanonical = dir.canonicalPath
            val fileCanonical = candidate.canonicalPath
            if (fileCanonical.startsWith(dirCanonical + File.separator)) {
                candidate
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun listLocalFiles(context: Context): List<LocalTxtFile> {
        val dir = notesDir(context)
        return dir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".txt", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                LocalTxtFile(
                    name = file.name,
                    lastModified = file.lastModified(),
                    sizeBytes = file.length()
                )
            }
            ?: emptyList()
    }

    fun readLocalFile(context: Context, fileName: String): Result<String> {
        return runCatching {
            val file = resolveSafeLocalFile(context, fileName)
                ?: throw IllegalArgumentException("Invalid file name")
            if (!file.exists() || !file.isFile) {
                throw IllegalStateException("File not found")
            }
            if (file.length() > MAX_TXT_SIZE_BYTES) {
                throw IllegalStateException("File too large")
            }
            file.readText(Charsets.UTF_8)
        }
    }

    fun saveLocalFile(context: Context, rawFileName: String, content: String): Result<LocalTxtFile> {
        return runCatching {
            val file = resolveSafeLocalFile(context, rawFileName)
                ?: throw IllegalArgumentException("Invalid file name")
            val bytes = content.toByteArray(Charsets.UTF_8)
            if (bytes.size > MAX_TXT_SIZE_BYTES) {
                throw IllegalStateException("File too large")
            }
            file.writeBytes(bytes)
            LocalTxtFile(
                name = file.name,
                lastModified = file.lastModified(),
                sizeBytes = file.length()
            )
        }
    }

    fun deleteLocalFile(context: Context, fileName: String): Boolean {
        val file = resolveSafeLocalFile(context, fileName) ?: return false
        return runCatching { file.delete() }.getOrDefault(false)
    }

    fun readExternalUri(context: Context, uri: Uri): Result<ExternalTxtDocument> {
        return runCatching {
            val displayName = resolveDisplayName(context, uri)
            val content = context.contentResolver.openInputStream(uri)?.use { input ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    total += read
                    if (total > MAX_TXT_SIZE_BYTES) {
                        throw IllegalStateException("File too large")
                    }
                    out.write(buffer, 0, read)
                }
                out.toString(Charsets.UTF_8.name())
            } ?: throw IllegalStateException("Unable to open file")

            ExternalTxtDocument(
                uriString = uri.toString(),
                displayName = normalizeFileName(displayName),
                content = content
            )
        }
    }

    fun writeExternalUri(context: Context, uri: Uri, content: String): Result<String> {
        return runCatching {
            val bytes = content.toByteArray(Charsets.UTF_8)
            if (bytes.size > MAX_TXT_SIZE_BYTES) {
                throw IllegalStateException("File too large")
            }
            val output = context.contentResolver.openOutputStream(uri, "wt")
                ?: context.contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("Unable to write file")
            output.use { stream ->
                stream.write(bytes)
                stream.flush()
            }
            normalizeFileName(resolveDisplayName(context, uri))
        }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        val fromCursor = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        }.getOrNull()
        if (!fromCursor.isNullOrBlank()) return fromCursor
        val lastSegment = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':')
        return lastSegment?.takeIf { it.isNotBlank() } ?: "nota.txt"
    }
}
