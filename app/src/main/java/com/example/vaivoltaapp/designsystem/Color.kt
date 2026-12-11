package com.example.vaivoltaapp.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Cores do Vai&Volta em três camadas, no método do Mo baile:
 * 1. [Brand]: valores literais do ícone (bumerangue). Não use direto em texto: o laranja tem 3,3:1 com branco.
 * 2. Derivados acessíveis: pares cor/on-cor com contraste medido (ver docs/melhorias/2026-12-10/CONFORMIDADE.md).
 * 3. Semânticos: [ColorScheme] do Material 3 + [StatusColors], por aparência (claro, escuro, alto contraste).
 * Componentes só leem o tema; nenhum conhece a aparência.
 */
object Brand {
    val Orange = Color(0xFFFF4E0A)
    val Red = Color(0xFFBB1000)
    val Cream = Color(0xFFFFED93)
    val Teal = Color(0xFF00AF95)
}

internal val LightScheme = lightColorScheme(
    primary = Color(0xFFB23A08), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCC), onPrimaryContainer = Color(0xFF3B0E00),
    secondary = Color(0xFF00695C), onSecondary = Color.White,
    secondaryContainer = Color(0xFFA6F2E3), onSecondaryContainer = Color(0xFF00201B),
    tertiary = Color(0xFF6B5A00), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFED93), onTertiaryContainer = Color(0xFF3D3200),
    error = Color(0xFFBA1A1A), onError = Color.White,
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8F4), onBackground = Color(0xFF211A16),
    surface = Color(0xFFFFF8F4), onSurface = Color(0xFF211A16),
    surfaceVariant = Color(0xFFF4DED4), onSurfaceVariant = Color(0xFF53433B),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFFFF1EA),
    surfaceContainer = Color(0xFFFBEBE3), surfaceContainerHigh = Color(0xFFF5E5DD),
    surfaceContainerHighest = Color(0xFFEFE0D8),
    outline = Color(0xFF85736B), outlineVariant = Color(0xFFD8C2B8),
    inverseSurface = Color(0xFF372E2A), inverseOnSurface = Color(0xFFFFEDE6), inversePrimary = Color(0xFFFFB59A),
)

internal val DarkScheme = darkColorScheme(
    primary = Color(0xFFFFB59A), onPrimary = Color(0xFF5C1A00),
    primaryContainer = Color(0xFF842700), onPrimaryContainer = Color(0xFFFFDBCC),
    secondary = Color(0xFF5FDBC6), onSecondary = Color(0xFF00382F),
    secondaryContainer = Color(0xFF005045), onSecondaryContainer = Color(0xFFA6F2E3),
    tertiary = Color(0xFFE1C64B), onTertiary = Color(0xFF383000),
    tertiaryContainer = Color(0xFF514400), onTertiaryContainer = Color(0xFFFFED93),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A120E), onBackground = Color(0xFFF0DFD8),
    surface = Color(0xFF1A120E), onSurface = Color(0xFFF0DFD8),
    surfaceVariant = Color(0xFF53433B), onSurfaceVariant = Color(0xFFD8C2B8),
    surfaceContainerLowest = Color(0xFF140D0A), surfaceContainerLow = Color(0xFF231A16),
    surfaceContainer = Color(0xFF271E1A), surfaceContainerHigh = Color(0xFF322824),
    surfaceContainerHighest = Color(0xFF3D332E),
    outline = Color(0xFFA08D85), outlineVariant = Color(0xFF53433B),
    inverseSurface = Color(0xFFF0DFD8), inverseOnSurface = Color(0xFF372E2A), inversePrimary = Color(0xFFB23A08),
)

/** Alto contraste: só sobrescreve tokens (Android 14+ "Contraste" do sistema ≥ médio). */
internal val LightHighContrastScheme = LightScheme.copy(
    primary = Color(0xFF7A2600), primaryContainer = Color(0xFF9E3200), onPrimaryContainer = Color.White,
    secondary = Color(0xFF003D35), secondaryContainer = Color(0xFF00574C), onSecondaryContainer = Color.White,
    onSurfaceVariant = Color(0xFF2E221C), outline = Color(0xFF4D3E37), outlineVariant = Color(0xFF4D3E37),
)
internal val DarkHighContrastScheme = DarkScheme.copy(
    primary = Color(0xFFFFECE5), onPrimary = Color.Black, primaryContainer = Color(0xFFFFB59A), onPrimaryContainer = Color.Black,
    secondary = Color(0xFFB9FFF0), onSurfaceVariant = Color(0xFFFFF5F1), onSurface = Color.White,
    outline = Color(0xFFEBD6CC), outlineVariant = Color(0xFFEBD6CC),
)

/** Cores de estado (sucesso, atenção, informação). Sempre usadas com ícone + texto, nunca sozinhas. */
@Immutable
data class StatusColors(
    val success: Color, val onSuccessContainer: Color, val successContainer: Color,
    val warning: Color, val onWarningContainer: Color, val warningContainer: Color,
    val info: Color, val onInfoContainer: Color, val infoContainer: Color,
)

internal val LightStatus = StatusColors(
    success = Color(0xFF1B6B2F), successContainer = Color(0xFFC8F2CC), onSuccessContainer = Color(0xFF002109),
    warning = Color(0xFF7A5200), warningContainer = Color(0xFFFFE08F), onWarningContainer = Color(0xFF261A00),
    info = Color(0xFF0B5F86), infoContainer = Color(0xFFC7E7FF), onInfoContainer = Color(0xFF001E2E),
)
internal val DarkStatus = StatusColors(
    success = Color(0xFF8FD99A), successContainer = Color(0xFF005320), onSuccessContainer = Color(0xFFC8F2CC),
    warning = Color(0xFFF5C451), warningContainer = Color(0xFF5C3E00), onWarningContainer = Color(0xFFFFE08F),
    info = Color(0xFF86CFFF), infoContainer = Color(0xFF004C6C), onInfoContainer = Color(0xFFC7E7FF),
)

internal fun ColorScheme.isLight() = background.luminanceApprox() > 0.5f
private fun Color.luminanceApprox() = 0.2126f * red + 0.7152f * green + 0.0722f * blue
