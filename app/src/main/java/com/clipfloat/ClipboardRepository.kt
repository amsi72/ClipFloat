package com.clipfloat

import android.content.Context
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

@Immutable
data class ClipItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val pinned: Boolean = false,
    val locked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt
)

object ClipboardRepository {
    private const val PREFS_NAME = "clipfloat_items_prefs"
    private const val KEY_ITEMS_JSON = "saved_clip_items_v1"
    const val MAX_UNPINNED_ITEMS = 100

    fun loadItems(context: Context): List<ClipItem> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ITEMS_JSON, null)
        if (raw.isNullOrBlank()) return emptyList()
        return sortItems(deserializeJson(raw))
    }

    fun saveItems(context: Context, items: List<ClipItem>) {
        val normalized = enforceLimitAndSort(items)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ITEMS_JSON, serializeJson(normalized))
            .apply()
    }

    fun addOrPromote(
        current: List<ClipItem>,
        rawText: String,
        pinned: Boolean = false,
        locked: Boolean = false,
        now: Long = System.currentTimeMillis()
    ): List<ClipItem> {
        val normalizedText = rawText.trimEnd()
        if (normalizedText.isBlank()) return sortItems(current)

        val existing = current.firstOrNull { it.text == normalizedText }
        val updatedList = if (existing != null) {
            current.map { item ->
                if (item.id == existing.id) {
                    item.copy(
                        pinned = item.pinned || pinned,
                        locked = item.locked || locked,
                        updatedAt = now
                    )
                } else {
                    item
                }
            }
        } else {
            current + ClipItem(
                text = normalizedText,
                pinned = pinned,
                locked = locked,
                createdAt = now,
                updatedAt = now
            )
        }
        return enforceLimitAndSort(updatedList)
    }

    fun updateItem(
        current: List<ClipItem>,
        id: String,
        newRawText: String,
        pinned: Boolean? = null,
        locked: Boolean? = null,
        now: Long = System.currentTimeMillis()
    ): List<ClipItem> {
        val normalizedText = newRawText.trimEnd()
        if (normalizedText.isBlank()) return sortItems(current)

        val target = current.firstOrNull { it.id == id } ?: return sortItems(current)
        val duplicateOther = current.firstOrNull { it.id != id && it.text == normalizedText }

        val updatedList = if (duplicateOther != null) {
            val mergedPinned = (pinned ?: target.pinned) || duplicateOther.pinned
            val mergedLocked = (locked ?: target.locked) || duplicateOther.locked
            current.filterNot { it.id == duplicateOther.id }.map { item ->
                if (item.id == id) {
                    item.copy(
                        text = normalizedText,
                        pinned = mergedPinned,
                        locked = mergedLocked,
                        updatedAt = now
                    )
                } else {
                    item
                }
            }
        } else {
            current.map { item ->
                if (item.id == id) {
                    item.copy(
                        text = normalizedText,
                        pinned = pinned ?: item.pinned,
                        locked = locked ?: item.locked,
                        updatedAt = now
                    )
                } else {
                    item
                }
            }
        }
        return enforceLimitAndSort(updatedList)
    }

    fun togglePin(
        current: List<ClipItem>,
        id: String,
        now: Long = System.currentTimeMillis()
    ): List<ClipItem> {
        val updated = current.map { item ->
            if (item.id == id) {
                item.copy(pinned = !item.pinned, updatedAt = now)
            } else {
                item
            }
        }
        return enforceLimitAndSort(updated)
    }

    fun toggleLock(
        current: List<ClipItem>,
        id: String,
        now: Long = System.currentTimeMillis()
    ): List<ClipItem> {
        val updated = current.map { item ->
            if (item.id == id) {
                item.copy(locked = !item.locked, updatedAt = now)
            } else {
                item
            }
        }
        return enforceLimitAndSort(updated)
    }

    fun deleteItem(current: List<ClipItem>, id: String): List<ClipItem> {
        return sortItems(current.filterNot { it.id == id })
    }

    fun clearUnpinned(current: List<ClipItem>): List<ClipItem> {
        return sortItems(current.filter { it.pinned })
    }

    internal fun enforceLimitAndSort(items: List<ClipItem>): List<ClipItem> {
        val pinned = items.filter { it.pinned }
            .sortedWith(compareByDescending<ClipItem> { it.updatedAt }.thenByDescending { it.createdAt })
        val unpinned = items.filterNot { it.pinned }
            .sortedWith(compareByDescending<ClipItem> { it.updatedAt }.thenByDescending { it.createdAt })
            .take(MAX_UNPINNED_ITEMS)
        return pinned + unpinned
    }

    internal fun sortItems(items: List<ClipItem>): List<ClipItem> {
        return items.sortedWith(
            compareByDescending<ClipItem> { it.pinned }
                .thenByDescending { it.updatedAt }
                .thenByDescending { it.createdAt }
        )
    }

    internal fun serializeJson(items: List<ClipItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("text", item.text)
            obj.put("pinned", item.pinned)
            obj.put("locked", item.locked)
            obj.put("createdAt", item.createdAt)
            obj.put("updatedAt", item.updatedAt)
            array.put(obj)
        }
        return array.toString()
    }

    internal fun deserializeJson(raw: String): List<ClipItem> {
        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<ClipItem>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val text = obj.optString("text", "")
                if (text.isBlank()) continue
                val id = obj.optString("id", "").ifBlank { UUID.randomUUID().toString() }
                val pinned = obj.optBoolean("pinned", false)
                val locked = obj.optBoolean("locked", false)
                val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                val updatedAt = obj.optLong("updatedAt", createdAt)
                result.add(
                    ClipItem(
                        id = id,
                        text = text,
                        pinned = pinned,
                        locked = locked,
                        createdAt = createdAt,
                        updatedAt = updatedAt
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }
}
