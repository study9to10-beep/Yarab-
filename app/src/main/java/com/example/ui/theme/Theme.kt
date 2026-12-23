package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val HeritageLightColorScheme = lightColorScheme(
    primary = GamosaCrimson,
    onPrimary = CreamLinen,
    primaryContainer = GamosaRoseContainer,
    onPrimaryContainer = GamosaOnRose,
    secondary = MugaBrass,
    onSecondary = CreamLinen,
    secondaryContainer = MugaAmberContainer,
    onSecondaryContainer = MugaOnAmber,
    tertiary = AssamTeaGreen,
    onTertiary = CreamLinen,
    tertiaryContainer = AssamTeaContainer,
    onTertiaryContainer = AssamOnTea,
    background = IvoryParchment,
    onBackground = EspressoInk,
    surface = CreamLinen,
    onSurface = EspressoInk,
    surfaceVariant = WarmPaper,
    onSurfaceVariant = SepiaText,
    surfaceContainerLowest = CreamLinen,
    surfaceContainerLow = IvoryParchment,
    surfaceContainer = WarmPaper,
    surfaceContainerHigh = AgedVellum,
    surfaceContainerHighest = ParchmentOutlineSubtle,
    outline = ParchmentOutline,
    outlineVariant = ParchmentOutlineSubtle,
    error = HeritageErrorLight,
    onError = CreamLinen,
    errorContainer = HeritageErrorContainerLight,
    onErrorContainer = GamosaCrimsonDeep
)

private val HeritageDarkColorScheme = darkColorScheme(
    primary = DarkCrimson,
    onPrimary = LibraryEspresso,
    primaryContainer = DarkCrimsonContainer,
    onPrimaryContainer = GamosaRoseContainer,
    secondary = DarkMugaGold,
    onSecondary = LibraryEspresso,
    secondaryContainer = DarkMugaContainer,
    onSecondaryContainer = MugaAmberContainer,
    tertiary = DarkTeaGreen,
    onTertiary = LibraryEspresso,
    tertiaryContainer = DarkTeaContainer,
    onTertiaryContainer = AssamTeaContainer,
    background = LibraryEspresso,
    onBackground = LibraryCreamInk,
    surface = LibraryWalnut,
    onSurface = LibraryCreamInk,
    surfaceVariant = LibraryMahogany,
    onSurfaceVariant = LibraryMutedInk,
    surfaceContainerLowest = LibraryEspresso,
    surfaceContainerLow = LibraryWalnut,
    surfaceContainer = LibraryMahogany,
    surfaceContainerHigh = LibraryOutline,
    surfaceContainerHighest = LibraryOutline,
    outline = LibraryOutline,
    outlineVariant = LibraryMahogany,
    error = DarkCrimson,
    onError = LibraryEspresso,
    errorContainer = DarkCrimsonContainer,
    onErrorContainer = GamosaRoseContainer
)

val HeritageShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun PorhaGuruTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) HeritageDarkColorScheme else HeritageLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = HeritageShapes,
        content = content
    )
}
