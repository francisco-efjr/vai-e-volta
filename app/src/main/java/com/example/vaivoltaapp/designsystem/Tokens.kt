package com.example.vaivoltaapp.designsystem

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Grade de 4 dp. Nomes por intenção; nada de dp cru nas telas. */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    /** Margem lateral das telas. */
    val screen = 16.dp
    /** Alvo mínimo de toque (Material/WCAG 2.5.8 com folga). */
    val touchTarget = 48.dp
}

/**
 * Raios concêntricos: interno = externo − padding. Cartão 16 com miniatura em padding 4 → miniatura 12.
 * Botões e chips de filtro são cápsulas (padrão do M3).
 */
object Radius {
    val chip = 8.dp
    val field = 12.dp
    val thumb = 12.dp
    val card = 16.dp
    val sheet = 28.dp
}

internal val VvShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(Radius.chip),
    medium = RoundedCornerShape(Radius.field),
    large = RoundedCornerShape(Radius.card),
    extraLarge = RoundedCornerShape(Radius.sheet),
)

/** Escala fechada; hierarquia por peso e cor. Fonte do sistema, em sp (respeita o tamanho de fonte do usuário). */
internal val VvTypography = Typography().run {
    copy(
        displaySmall = displaySmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.25).sp),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = labelLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

/** Números alinhados (preços, datas, contadores). */
val TextStyle.tabular: TextStyle get() = copy(fontFeatureSettings = "tnum")

/**
 * Movimento por mola (parâmetros do Mo baile: smooth = sem bounce, snappy = bounce 0,15).
 * Com "Remover animações" do sistema, as molas viram snap: a sobrescrita é no token, não no componente.
 */
@Immutable
data class Motion(val reduced: Boolean) {
    fun <T> smooth(): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 157.91f)

    fun <T> snappy(): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = 0.85f, stiffness = 322.27f)
}
