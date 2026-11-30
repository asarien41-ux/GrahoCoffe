package com.example.grahocoffe.model

import androidx.compose.ui.graphics.vector.ImageVector

data class Menu(
    val ikon: ImageVector,
    val judul: String,
    val onClick: () -> Unit
)
