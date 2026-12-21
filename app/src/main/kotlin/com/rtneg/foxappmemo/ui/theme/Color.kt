package com.rtneg.foxappmemo.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Default theme seed colour: the brand fox orange (#F6882D), originally the
 * background colour of the fox app icons. Every other UI colour is derived
 * from the seed at runtime (see [buildLightColorScheme] / [buildDarkColorScheme]),
 * so changing this value (or picking another colour in Settings) re-themes
 * the whole app consistently.
 */
val DefaultSeedColor = Color(0xFFF6882D)

// Status badge colors (functional colours; intentionally unchanged)
val StatusColorWishlist = Color(0xFF3F51B5)
val StatusColorTrying = Color(0xFF2196F3)
val StatusColorOngoing = Color(0xFF00BCD4)
val StatusColorMain = Color(0xFF4CAF50)
val StatusColorToUninstall = Color(0xFFFF6D00)
val StatusColorUninstalled = Color(0xFF757575)
val StatusColorBlacklist = Color(0xFFF44336)
val StatusColorReconsider = Color(0xFF9C27B0)
