package com.rtneg.foxappmemo.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.max
import kotlin.math.min

/**
 * Holds the user-chosen theme seed colour as Compose state and persists it
 * in SharedPreferences. [init] must be called once at app start (MainActivity)
 * before the first frame reads [seedColor].
 */
object ThemeState {
    private const val PREFS_NAME = "app_theme"
    private const val KEY_SEED = "seed_color"

    var seedColor: Color by mutableStateOf(DefaultSeedColor)
        private set

    fun init(context: Context) {
        val argb = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_SEED, DefaultSeedColor.toArgb())
        seedColor = Color(argb)
    }

    fun set(context: Context, color: Color) {
        seedColor = color
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putInt(KEY_SEED, color.toArgb()).apply()
    }
}

@Composable
fun FoxAppMemoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        buildDarkColorScheme(ThemeState.seedColor)
    } else {
        buildLightColorScheme(ThemeState.seedColor)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}

// --- Seed-colour scheme generation -----------------------------------------
//
// The whole palette is derived from a single seed colour using HSL
// manipulation, so the user only picks one colour and light/dark variants,
// containers and neutrals follow automatically.

/** Convert an RGB [Color] to HSL: hue in 0..360, saturation/lightness in 0..1. */
internal fun Color.toHsl(): FloatArray {
    val r = red
    val g = green
    val b = blue
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val l = (maxC + minC) / 2f
    if (maxC == minC) return floatArrayOf(0f, 0f, l)
    val d = maxC - minC
    val s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
    val h = when (maxC) {
        r -> 60f * (((g - b) / d + (if (g < b) 6f else 0f)))
        g -> 60f * ((b - r) / d + 2f)
        else -> 60f * ((r - g) / d + 4f)
    }
    return floatArrayOf(h, s, l)
}

private fun hsl(hue: Float, saturation: Float, lightness: Float): Color =
    Color.hsl(hue % 360f, saturation.coerceIn(0f, 1f), lightness.coerceIn(0f, 1f))

private fun buildLightColorScheme(seed: Color): ColorScheme {
    val h = seed.toHsl()[0]
    val s = seed.toHsl()[1]
    val l = seed.toHsl()[2]
    // Keep primary dark enough for white text, light enough to stay vivid.
    val primaryL = l.coerceIn(0.32f, 0.52f)
    return lightColorScheme(
        primary = hsl(h, s, primaryL),
        onPrimary = Color.White,
        primaryContainer = hsl(h, s * 0.75f, 0.89f),
        onPrimaryContainer = hsl(h, min(1f, s * 1.1f), 0.16f),
        inversePrimary = hsl(h, s * 0.8f, 0.78f),
        secondary = hsl(h, s * 0.45f, 0.42f),
        onSecondary = Color.White,
        secondaryContainer = hsl(h, s * 0.35f, 0.87f),
        onSecondaryContainer = hsl(h, s * 0.6f, 0.14f),
        tertiary = hsl(h + 30f, s * 0.55f, 0.44f),
        onTertiary = Color.White,
        tertiaryContainer = hsl(h + 30f, s * 0.4f, 0.88f),
        onTertiaryContainer = hsl(h + 30f, s * 0.5f, 0.15f),
        background = hsl(h, s * 0.12f, 0.985f),
        onBackground = hsl(h, s * 0.25f, 0.13f),
        surface = hsl(h, s * 0.12f, 0.985f),
        onSurface = hsl(h, s * 0.25f, 0.13f),
        surfaceVariant = hsl(h, s * 0.16f, 0.91f),
        onSurfaceVariant = hsl(h, s * 0.15f, 0.36f),
        surfaceTint = hsl(h, s, primaryL),
        inverseSurface = hsl(h, s * 0.2f, 0.14f),
        inverseOnSurface = hsl(h, s * 0.1f, 0.95f),
        outline = hsl(h, s * 0.1f, 0.55f),
        outlineVariant = hsl(h, s * 0.12f, 0.82f),
    )
}

private fun buildDarkColorScheme(seed: Color): ColorScheme {
    val h = seed.toHsl()[0]
    val s = seed.toHsl()[1]
    return darkColorScheme(
        primary = hsl(h, s * 0.9f, 0.78f),
        onPrimary = hsl(h, s, 0.14f),
        primaryContainer = hsl(h, s * 0.75f, 0.30f),
        onPrimaryContainer = hsl(h, s * 0.7f, 0.90f),
        inversePrimary = hsl(h, s, 0.48f),
        secondary = hsl(h, s * 0.4f, 0.75f),
        onSecondary = hsl(h, s * 0.5f, 0.12f),
        secondaryContainer = hsl(h, s * 0.3f, 0.26f),
        onSecondaryContainer = hsl(h, s * 0.35f, 0.88f),
        tertiary = hsl(h + 30f, s * 0.5f, 0.74f),
        onTertiary = hsl(h + 30f, s * 0.5f, 0.12f),
        tertiaryContainer = hsl(h + 30f, s * 0.35f, 0.28f),
        onTertiaryContainer = hsl(h + 30f, s * 0.4f, 0.88f),
        background = hsl(h, s * 0.18f, 0.07f),
        onBackground = hsl(h, s * 0.12f, 0.91f),
        surface = hsl(h, s * 0.18f, 0.09f),
        onSurface = hsl(h, s * 0.12f, 0.91f),
        surfaceVariant = hsl(h, s * 0.15f, 0.16f),
        onSurfaceVariant = hsl(h, s * 0.1f, 0.78f),
        surfaceTint = hsl(h, s * 0.9f, 0.78f),
        inverseSurface = hsl(h, s * 0.12f, 0.96f),
        inverseOnSurface = hsl(h, s * 0.2f, 0.12f),
        outline = hsl(h, s * 0.1f, 0.58f),
        outlineVariant = hsl(h, s * 0.12f, 0.24f),
    )
}
