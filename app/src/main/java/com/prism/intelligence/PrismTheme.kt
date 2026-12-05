package com.prism.intelligence
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Midnight=Color(0xFF080E1A)
val SurfaceCard=Color(0xFF111B2E)
val SurfaceBorder=Color(0xFF1E2D4A)
val Teal=Color(0xFF14B8A6)
val Cyan=Color(0xFF38BDF8)
val PrimaryText=Color(0xFFF8FAFC)
val SecondaryText=Color(0xFF94A3B8)
val MutedText=Color(0xFF64748B)
@Composable fun PrismTheme(content:@Composable ()->Unit){
 MaterialTheme(colorScheme=darkColorScheme(primary=Teal,secondary=Cyan,background=Midnight,surface=SurfaceCard,onBackground=PrimaryText,onSurface=PrimaryText),content=content)
}
