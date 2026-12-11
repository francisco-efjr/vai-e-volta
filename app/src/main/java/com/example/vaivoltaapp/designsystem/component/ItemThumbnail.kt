package com.example.vaivoltaapp.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import coil3.compose.AsyncImage
import com.example.vaivoltaapp.designsystem.Radius
import com.example.vaivoltaapp.ui.common.categoryIcon

/**
 * Foto do objeto ou, sem foto, o ícone da categoria em fundo neutro (nunca imagem genérica de banco).
 * A imagem é decorativa: o título vem ao lado, então contentDescription fica nulo.
 */
@Composable
fun ItemThumbnail(
    photo: String?,
    categoryIconKey: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(Radius.thumb),
    iconSize: Dp = 32.dp,
) {
    val (container, content) = placeholderColors(categoryIconKey)
    Box(
        modifier.clip(shape).background(if (photo != null) MaterialTheme.colorScheme.surfaceContainerHigh else container),
        contentAlignment = Alignment.Center,
    ) {
        if (photo != null) {
            AsyncImage(model = photo, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Icon(
                categoryIcon(categoryIconKey), contentDescription = null,
                tint = content, modifier = Modifier.size(iconSize),
            )
        }
    }
}

/** Sem foto, cada categoria tem um par de cor fixo (container + on-container com contraste do tema). */
@Composable
private fun placeholderColors(key: String): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> {
    val c = MaterialTheme.colorScheme
    val s = com.example.vaivoltaapp.designsystem.VvTheme.status
    return when (key) {
        "tools" -> c.primaryContainer to c.onPrimaryContainer
        "electronics" -> s.infoContainer to s.onInfoContainer
        "sports" -> c.secondaryContainer to c.onSecondaryContainer
        "books" -> c.tertiaryContainer to c.onTertiaryContainer
        "party" -> s.successContainer to s.onSuccessContainer
        "kids" -> s.warningContainer to s.onWarningContainer
        else -> c.surfaceContainerHigh to c.onSurfaceVariant
    }
}
