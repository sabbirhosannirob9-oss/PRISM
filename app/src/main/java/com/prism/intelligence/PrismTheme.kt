package com.prism.intelligence

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Midnight = Color(0xFF080E1A)
val SurfaceCard = Color(0xFF111B2E)
val SurfaceBorder = Color(0xFF26364F)

val Teal = Color(0xFF14B8A6)
val Cyan = Color(0xFF38BDF8)

val PrimaryText = Color(0xFFF8FAFC)
val SecondaryText = Color(0xFF94A3B8)
val MutedText = Color(0xFF64748B)

@Composable
fun PrismTheme(
    content: @Composable () -> Unit
) {

    val colors = darkColorScheme(

        primary = Teal,
        secondary = Cyan,

        background = Midnight,
        surface = SurfaceCard,

        onPrimary = Color.White,
        onSecondary = Midnight,

        onBackground = PrimaryText,
        onSurface = PrimaryText,

        surfaceVariant = SurfaceBorder,
        onSurfaceVariant = SecondaryText,

        error = Color(0xFFFF7777)
    )

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
