package com.example.vaivoltaapp.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.VaiEVoltaTheme
import com.example.vaivoltaapp.designsystem.VvTheme
import com.example.vaivoltaapp.domain.LoanStatus

/** Estado visual de um empréstimo. "Atrasado" é derivado (ativo + passou da data), não é status gravado. */
enum class LoanBadge { REQUESTED, APPROVED, ACTIVE, OVERDUE, RETURNED, DECLINED, CANCELLED }

fun badgeFor(status: LoanStatus, endEpochDay: Long, todayEpochDay: Long): LoanBadge = when (status) {
    LoanStatus.REQUESTED -> LoanBadge.REQUESTED
    LoanStatus.APPROVED -> LoanBadge.APPROVED
    LoanStatus.ACTIVE -> if (todayEpochDay > endEpochDay) LoanBadge.OVERDUE else LoanBadge.ACTIVE
    LoanStatus.RETURNED -> LoanBadge.RETURNED
    LoanStatus.DECLINED -> LoanBadge.DECLINED
    LoanStatus.CANCELLED -> LoanBadge.CANCELLED
}

fun LoanBadge.label(): String = when (this) {
    LoanBadge.REQUESTED -> "Aguardando resposta"
    LoanBadge.APPROVED -> "Aprovado"
    LoanBadge.ACTIVE -> "Em andamento"
    LoanBadge.OVERDUE -> "Atrasado"
    LoanBadge.RETURNED -> "Devolvido"
    LoanBadge.DECLINED -> "Recusado"
    LoanBadge.CANCELLED -> "Cancelado"
}

/**
 * Selo de status: **ícone + cor + texto**, nunca só cor (WCAG 1.4.1).
 * Quando usar: em listas e no topo do detalhe do empréstimo.
 * Exemplo: `LoanStatusBadge(LoanBadge.OVERDUE)`
 */
@Composable
fun LoanStatusBadge(badge: LoanBadge, modifier: Modifier = Modifier) {
    val (icon, colors) = visual(badge)
    val label = badge.label()
    Row(
        modifier
            .background(colors.first, CircleShape)
            .padding(horizontal = Spacing.sm + Spacing.xxs, vertical = Spacing.xs)
            .semantics(mergeDescendants = true) { contentDescription = "Status: $label" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Icon(icon, contentDescription = null, tint = colors.second, modifier = Modifier.size(16.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.second)
    }
}

@Composable
private fun visual(badge: LoanBadge): Pair<ImageVector, Pair<Color, Color>> {
    val s = VvTheme.status
    val c = MaterialTheme.colorScheme
    return when (badge) {
        LoanBadge.REQUESTED -> Icons.Outlined.HourglassTop to (s.warningContainer to s.onWarningContainer)
        LoanBadge.APPROVED -> Icons.Outlined.CheckCircle to (s.infoContainer to s.onInfoContainer)
        LoanBadge.ACTIVE -> Icons.Outlined.SwapHoriz to (c.secondaryContainer to c.onSecondaryContainer)
        LoanBadge.OVERDUE -> Icons.Outlined.WarningAmber to (c.errorContainer to c.onErrorContainer)
        LoanBadge.RETURNED -> Icons.Outlined.Inventory2 to (s.successContainer to s.onSuccessContainer)
        LoanBadge.DECLINED -> Icons.Outlined.Block to (c.surfaceContainerHighest to c.onSurfaceVariant)
        LoanBadge.CANCELLED -> Icons.Outlined.DoNotDisturbOn to (c.surfaceContainerHighest to c.onSurfaceVariant)
    }
}

@Preview(name = "Claro")
@Preview(name = "Escuro", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoanStatusBadgePreview() = VaiEVoltaTheme {
    androidx.compose.material3.Surface {
        androidx.compose.foundation.layout.Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            LoanBadge.entries.forEach { LoanStatusBadge(it) }
        }
    }
}
