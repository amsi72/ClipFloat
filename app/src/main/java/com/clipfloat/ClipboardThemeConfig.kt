package com.clipfloat

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

@Immutable
data class ClipboardThemeConfig(
    val background: Color,
    val header: Color,
    val card: Color,
    val cardText: Color,
    val pinnedCard: Color,
    val pinnedCardText: Color,
    val actionSurface: Color,
    val actionSurfaceText: Color,
    val accent: Color,
    val accentText: Color
)

@Immutable
data class ClipboardThemePreset(
    val id: String,
    val name: String,
    val config: ClipboardThemeConfig
)

object ClipboardThemeRepository {
    private const val PREFS_NAME = "clipfloat_prefs"
    private const val KEY_TRANSPARENCY = "window_transparency"
    private const val KEY_BG = "theme_background"
    private const val KEY_HEADER = "theme_header"
    private const val KEY_CARD = "theme_card"
    private const val KEY_CARD_TEXT = "theme_card_text"
    private const val KEY_PINNED_CARD = "theme_pinned_card"
    private const val KEY_PINNED_CARD_TEXT = "theme_pinned_card_text"
    private const val KEY_ACTION_SURFACE = "theme_action_surface"
    private const val KEY_ACTION_SURFACE_TEXT = "theme_action_surface_text"
    private const val KEY_ACCENT = "theme_accent"
    private const val KEY_ACCENT_TEXT = "theme_accent_text"

    val backgroundSwatches: List<Color> = listOf(
        Color(0xFF000000),
        Color(0xFF1A1D24),
        Color(0xFF23303D),
        Color(0xFF10221E),
        Color(0xFF231932),
        Color(0xFF251E19),
        Color(0xFFF0F2F6),
        Color(0xFFFFFFFF)
    )

    val cardSwatches: List<Color> = listOf(
        Color(0xFF121418),
        Color(0xFF282D38),
        Color(0xFF2D3C4B),
        Color(0xFF1A3F36),
        Color(0xFF34294F),
        Color(0xFF342A23),
        Color(0xFFFFFFFF),
        Color(0xFFE6E9EF)
    )

    val pinnedCardSwatches: List<Color> = listOf(
        Color(0xFF18222D),
        Color(0xFF2E3B4A),
        Color(0xFF1B2B26),
        Color(0xFF362A1B),
        Color(0xFF2C2042),
        Color(0xFFFFF8E7),
        Color(0xFFEAF3FF),
        Color(0xFFE8F7EF)
    )

    val actionSurfaceSwatches: List<Color> = listOf(
        Color(0xFF1B2631),
        Color(0xFF252F3E),
        Color(0xFF4F6B7A),
        Color(0xFF155E4B),
        Color(0xFF5A254B),
        Color(0xFF6E5A4F),
        Color(0xFFD5DCE4),
        Color(0xFFE6E9EF)
    )

    val accentSwatches: List<Color> = listOf(
        Color(0xFFD9A441),
        Color(0xFF1A6BFF),
        Color(0xFF00C875),
        Color(0xFF0097A7),
        Color(0xFFFFA000),
        Color(0xFFFF5700),
        Color(0xFF8E5BFF),
        Color(0xFFE53935)
    )

    val presets: List<ClipboardThemePreset> = listOf(
        ClipboardThemePreset(
            id = "saturno_orbita",
            name = "Saturno Órbita",
            config = ClipboardThemeConfig(
                background = Color(0xFF23303D),
                header = Color(0xFF1B2631),
                card = Color(0xFF2D3C4B),
                cardText = Color(0xFFF4F6FA),
                pinnedCard = Color(0xFF364859),
                pinnedCardText = Color(0xFFF7F6F1),
                actionSurface = Color(0xFF4F6B7A),
                actionSurfaceText = Color(0xFFF7F6F1),
                accent = Color(0xFFD9A441),
                accentText = Color(0xFF1B242B)
            )
        ),
        ClipboardThemePreset(
            id = "grafite",
            name = "Grafite",
            config = ClipboardThemeConfig(
                background = Color(0xFF1A1D24),
                header = Color(0xFF14171D),
                card = Color(0xFF252A34),
                cardText = Color(0xFFF4F6FA),
                pinnedCard = Color(0xFF233047),
                pinnedCardText = Color(0xFFF4F6FA),
                actionSurface = Color(0xFF283242),
                actionSurfaceText = Color(0xFFF4F6FA),
                accent = Color(0xFF1A6BFF),
                accentText = Color(0xFFFFFFFF)
            )
        ),
        ClipboardThemePreset(
            id = "amoled",
            name = "AMOLED",
            config = ClipboardThemeConfig(
                background = Color(0xFF000000),
                header = Color(0xFF000000),
                card = Color(0xFF121418),
                cardText = Color(0xFFFFFFFF),
                pinnedCard = Color(0xFF10241C),
                pinnedCardText = Color(0xFFFFFFFF),
                actionSurface = Color(0xFF1E242D),
                actionSurfaceText = Color(0xFFFFFFFF),
                accent = Color(0xFF00C875),
                accentText = Color(0xFF000000)
            )
        ),
        ClipboardThemePreset(
            id = "claro",
            name = "Claro",
            config = ClipboardThemeConfig(
                background = Color(0xFFF0F2F6),
                header = Color(0xFFE6E9EF),
                card = Color(0xFFFFFFFF),
                cardText = Color(0xFF181C22),
                pinnedCard = Color(0xFFEAF3FF),
                pinnedCardText = Color(0xFF181C22),
                actionSurface = Color(0xFFD5DCE4),
                actionSurfaceText = Color(0xFF181C22),
                accent = Color(0xFF1A6BFF),
                accentText = Color(0xFFFFFFFF)
            )
        ),
        ClipboardThemePreset(
            id = "esmeralda",
            name = "Esmeralda",
            config = ClipboardThemeConfig(
                background = Color(0xFF10221E),
                header = Color(0xFF0C1A17),
                card = Color(0xFF1A3F36),
                cardText = Color(0xFFE6F4F1),
                pinnedCard = Color(0xFF174E40),
                pinnedCardText = Color(0xFFE6F4F1),
                actionSurface = Color(0xFF155E4B),
                actionSurfaceText = Color(0xFFE6F4F1),
                accent = Color(0xFF00C875),
                accentText = Color(0xFF071915)
            )
        ),
        ClipboardThemePreset(
            id = "ambar",
            name = "Âmbar",
            config = ClipboardThemeConfig(
                background = Color(0xFF251E19),
                header = Color(0xFF1D1713),
                card = Color(0xFF342A23),
                cardText = Color(0xFFFFF8E7),
                pinnedCard = Color(0xFF453626),
                pinnedCardText = Color(0xFFFFF8E7),
                actionSurface = Color(0xFF6E5A4F),
                actionSurfaceText = Color(0xFFFFF8E7),
                accent = Color(0xFFD9A441),
                accentText = Color(0xFF1B140E)
            )
        )
    )

    fun loadTransparency(context: Context): Float {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_TRANSPARENCY, 0.04f).coerceIn(0f, 1f)
    }

    fun saveTransparency(context: Context, transparency: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_TRANSPARENCY, transparency.coerceIn(0f, 1f))
            .apply()
    }

    fun loadTheme(context: Context): ClipboardThemeConfig {
        val default = presets.first().config
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_BG)) return default
        return ClipboardThemeConfig(
            background = Color(prefs.getInt(KEY_BG, default.background.toArgb())),
            header = Color(prefs.getInt(KEY_HEADER, default.header.toArgb())),
            card = Color(prefs.getInt(KEY_CARD, default.card.toArgb())),
            cardText = Color(prefs.getInt(KEY_CARD_TEXT, default.cardText.toArgb())),
            pinnedCard = Color(prefs.getInt(KEY_PINNED_CARD, default.pinnedCard.toArgb())),
            pinnedCardText = Color(prefs.getInt(KEY_PINNED_CARD_TEXT, default.pinnedCardText.toArgb())),
            actionSurface = Color(prefs.getInt(KEY_ACTION_SURFACE, default.actionSurface.toArgb())),
            actionSurfaceText = Color(prefs.getInt(KEY_ACTION_SURFACE_TEXT, default.actionSurfaceText.toArgb())),
            accent = Color(prefs.getInt(KEY_ACCENT, default.accent.toArgb())),
            accentText = Color(prefs.getInt(KEY_ACCENT_TEXT, default.accentText.toArgb()))
        )
    }

    fun saveTheme(context: Context, config: ClipboardThemeConfig) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_BG, config.background.toArgb())
            .putInt(KEY_HEADER, config.header.toArgb())
            .putInt(KEY_CARD, config.card.toArgb())
            .putInt(KEY_CARD_TEXT, config.cardText.toArgb())
            .putInt(KEY_PINNED_CARD, config.pinnedCard.toArgb())
            .putInt(KEY_PINNED_CARD_TEXT, config.pinnedCardText.toArgb())
            .putInt(KEY_ACTION_SURFACE, config.actionSurface.toArgb())
            .putInt(KEY_ACTION_SURFACE_TEXT, config.actionSurfaceText.toArgb())
            .putInt(KEY_ACCENT, config.accent.toArgb())
            .putInt(KEY_ACCENT_TEXT, config.accentText.toArgb())
            .apply()
    }
}
