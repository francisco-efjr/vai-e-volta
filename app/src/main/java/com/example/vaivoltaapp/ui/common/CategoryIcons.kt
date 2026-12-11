package com.example.vaivoltaapp.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.ui.graphics.vector.ImageVector

fun categoryIcon(key: String): ImageVector = when (key) {
    "tools" -> Icons.Outlined.Build
    "electronics" -> Icons.Outlined.Devices
    "sports" -> Icons.Outlined.SportsSoccer
    "books" -> Icons.Outlined.MenuBook
    "party" -> Icons.Outlined.Celebration
    "kids" -> Icons.Outlined.ChildCare
    else -> Icons.Outlined.Category
}
