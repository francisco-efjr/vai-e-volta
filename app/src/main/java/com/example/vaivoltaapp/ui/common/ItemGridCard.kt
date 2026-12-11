package com.example.vaivoltaapp.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.vaivoltaapp.data.local.ItemCard
import com.example.vaivoltaapp.designsystem.Radius
import com.example.vaivoltaapp.designsystem.Spacing
import com.example.vaivoltaapp.designsystem.component.ItemThumbnail
import com.example.vaivoltaapp.designsystem.component.RatingLabel
import com.example.vaivoltaapp.designsystem.tabular
import com.example.vaivoltaapp.domain.formatBrl

/**
 * Cartão de objeto na grade. Sem moldura de card: foto + texto, a hierarquia vem do peso.
 * Toque no cartão abre o detalhe; o coração é um alvo separado de 48 dp.
 */
@Composable
fun ItemGridCard(
    card: ItemCard,
    onClick: () -> Unit,
    onToggleFavorite: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val item = card.item
    Column(
        modifier
            .clip(RoundedCornerShape(Radius.card))
            .clickable(onClickLabel = "Abrir ${item.title}", role = Role.Button, onClick = onClick)
            .padding(Spacing.xs),
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        Box {
            ItemThumbnail(
                photo = item.photos.firstOrNull(), categoryIconKey = card.categoryIconKey,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f), iconSize = androidx.compose.ui.unit.Dp(40f),
            )
            if (card.isLent) {
                Surface(
                    color = MaterialTheme.colorScheme.inverseSurface, shape = RoundedCornerShape(Radius.chip),
                    modifier = Modifier.align(Alignment.BottomStart).padding(Spacing.sm),
                ) {
                    Text(
                        "Emprestado agora", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xxs),
                    )
                }
            }
            if (onToggleFavorite != null) {
                FilledTonalIconToggleButton(
                    checked = card.isFavorite, onCheckedChange = { onToggleFavorite() },
                    colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                        checkedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                        checkedContentColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.align(Alignment.TopEnd).semantics {
                        contentDescription = "Favoritar ${item.title}"
                        stateDescription = if (card.isFavorite) "Nos favoritos" else "Fora dos favoritos"
                    },
                ) {
                    Icon(if (card.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = null)
                }
            }
        }
        Text(
            item.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = Spacing.xs),
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                item.dailyPriceCents.formatBrl(),
                style = MaterialTheme.typography.titleSmall.tabular.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(" /dia", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            RatingLabel(card.rating, card.reviewCount)
            Text(
                item.city.substringBefore(","), style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
