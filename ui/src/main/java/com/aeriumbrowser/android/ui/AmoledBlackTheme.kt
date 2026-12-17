// Copyright 2026 Aerium Browser
// SPDX-License-Identifier: GPL-3.0-only

package com.aeriumbrowser.android.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aeriumbrowser.android.api.ThemeTokens

//
// Material 3 "AMOLED Black".
//
// The background and surface tokens are pure #000000: on an AMOLED panel a black
// pixel emits no light, so this is a genuine battery saver rather than a dark grey
// imitation. Everything else is tuned to stay readable against that black while
// keeping the accent bright enough to be visible in sunlight.
//
// The accent is a warm "egg yolk" amber (a nod to the jajuwa branch). Swap the
// three Yolk* constants if you want a different accent — nothing else needs to
// change, including the tokens handed to the native side below.
//

private val Yolk = Color(0xFFFFD54F)
private val YolkOn = Color(0xFF1C1500)
private val YolkContainer = Color(0xFF3A2C00)
private val YolkOnContainer = Color(0xFFFFE082)

private val AmoledColors = darkColorScheme(
    primary = Yolk,
    onPrimary = YolkOn,
    primaryContainer = YolkContainer,
    onPrimaryContainer = YolkOnContainer,
    inversePrimary = Color(0xFF8A6E00),

    secondary = Color(0xFFC9C5D0),
    onSecondary = Color(0xFF211F26),
    secondaryContainer = Color(0xFF37343D),
    onSecondaryContainer = Color(0xFFE6E1E9),

    tertiary = Color(0xFF8BD7C1),
    onTertiary = Color(0xFF00201A),
    tertiaryContainer = Color(0xFF123B32),
    onTertiaryContainer = Color(0xFFA7F0DA),

    // The whole point of the theme: true black, not 0xFF121212.
    background = Color(0xFF000000),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF1D1B20),
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceTint = Yolk,
    inverseSurface = Color(0xFFE6E1E5),
    inverseOnSurface = Color(0xFF1D1B20),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),

    outline = Color(0xFF8E8993),
    outlineVariant = Color(0xFF49454F),
    scrim = Color(0xFF000000),
)

private val AmoledShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val AmoledTypography = Typography()

/**
 * The Material 3 theme used by every Aerium surface.
 *
 * Deliberately always dark: an "AMOLED Black" theme that follows the system into
 * light mode would defeat its own purpose, so there is no `darkTheme` switch.
 */
@Composable
fun AmoledBlackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AmoledColors,
        shapes = AmoledShapes,
        typography = AmoledTypography,
        content = content,
    )
}

/** The same values as [AmoledColors], handed to the native browser chrome. */
internal fun amoledThemeTokens(): ThemeTokens = ThemeTokens(
    0xFF000000.toInt(), // background — true black
    0xFF000000.toInt(), // surface — true black
    0xFFE6E1E5.toInt(), // onSurface
    0xFFFFD54F.toInt(), // accent — egg yolk amber
    0x33FFD54F.toInt(), // haze — translucent accent for scrims
    28f, // Material 3 extra-large corner
)
