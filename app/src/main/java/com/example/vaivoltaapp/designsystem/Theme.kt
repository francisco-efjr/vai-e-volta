package com.example.vaivoltaapp.designsystem

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

val LocalStatusColors = staticCompositionLocalOf { LightStatus }
val LocalMotion = staticCompositionLocalOf { Motion(reduced = false) }

/**
 * Tema do Vai&Volta. Escolhe a aparência a partir do sistema: claro/escuro, alto contraste
 * (Android 14+) e "Remover animações". Sem cor dinâmica de propósito: a identidade é a do bumerangue.
 */
@Composable
fun VaiEVoltaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean? = null,
    reduceMotion: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val hc = highContrast ?: remember(context) { context.systemHighContrast() }
    val reduced = reduceMotion ?: remember(context) { context.animationsDisabled() }
    val scheme = when {
        darkTheme && hc -> DarkHighContrastScheme
        darkTheme -> DarkScheme
        hc -> LightHighContrastScheme
        else -> LightScheme
    }
    CompositionLocalProvider(
        LocalStatusColors provides if (darkTheme) DarkStatus else LightStatus,
        LocalMotion provides Motion(reduced),
    ) {
        MaterialTheme(colorScheme = scheme, typography = VvTypography, shapes = VvShapes, content = content)
    }
}

object VvTheme {
    val status: StatusColors @Composable @ReadOnlyComposable get() = LocalStatusColors.current
    val motion: Motion @Composable @ReadOnlyComposable get() = LocalMotion.current
}

private fun Context.systemHighContrast(): Boolean =
    Build.VERSION.SDK_INT >= 34 &&
        (getSystemService(Context.UI_MODE_SERVICE) as UiModeManager).contrast >= 0.5f

private fun Context.animationsDisabled(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
