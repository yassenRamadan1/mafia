package com.example.mafia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class MafiaSpacing(
    val default: Dp = 0.dp,
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val extraLarge: Dp = 32.dp,
    val massive: Dp = 48.dp
)

@Immutable
data class MafiaShapes(
    val small: Dp = 8.dp, // rounded-lg
    val medium: Dp = 12.dp, // rounded-xl
    val large: Dp = 16.dp, // rounded-2xl
    val extraLarge: Dp = 24.dp // rounded-3xl
)

@Immutable
data class MafiaRoleColors(
    val mafia: Color = MafiaColor,
    val doctor: Color = DoctorColor,
    val investigator: Color = InvestigatorColor,
    val citizen: Color = CitizenColor
)

val LocalMafiaSpacing = staticCompositionLocalOf { MafiaSpacing() }
val LocalMafiaShapes = staticCompositionLocalOf { MafiaShapes() }
val LocalMafiaRoleColors = staticCompositionLocalOf { MafiaRoleColors() }

private val MafiaColorScheme = darkColorScheme(
    primary = Blue600,
    onPrimary = Color.White,
    secondary = Red600,
    onSecondary = Color.White,
    tertiary = Green600,
    background = Slate950,
    onBackground = Slate100,
    surface = Slate900,
    onSurface = Slate100,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    outline = Slate700,
    error = Red600,
    onError = Color.White
)

@Composable
fun MafiaTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalMafiaSpacing provides MafiaSpacing(),
        LocalMafiaShapes provides MafiaShapes(),
        LocalMafiaRoleColors provides MafiaRoleColors()
    ) {
        MaterialTheme(
            colorScheme = MafiaColorScheme,
            typography = Typography,
            content = content
        )
    }
}

object MafiaTheme {
    val spacing: MafiaSpacing
        @Composable
        get() = LocalMafiaSpacing.current
    
    val shapes: MafiaShapes
        @Composable
        get() = LocalMafiaShapes.current

    val roleColors: MafiaRoleColors
        @Composable
        get() = LocalMafiaRoleColors.current
}
