package com.sys32.jim

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class JimPalette(
    val id: String,
    val name: String,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val accent: Color,
    val text: Color,
    val muted: Color,
    val dark: Boolean = true,
)

val JimPalettes = listOf(
    JimPalette("lime", "Lime", Color(0xFF090B0A), Color(0xFF141816), Color(0xFF222926), Color(0xFFC6F36B), Color(0xFFF0F3ED), Color(0xFF98A19B)),
    JimPalette("ocean", "Ocean", Color(0xFF07111C), Color(0xFF101F30), Color(0xFF1B3046), Color(0xFF63D6E8), Color(0xFFEAF5FA), Color(0xFF8CA7B7)),
    JimPalette("violet", "Violet", Color(0xFF100D1B), Color(0xFF1C1730), Color(0xFF2C2444), Color(0xFFB9A0FF), Color(0xFFF2EDFF), Color(0xFFA69BBF)),
    JimPalette("ember", "Ember", Color(0xFF17100E), Color(0xFF251916), Color(0xFF38251F), Color(0xFFFFA477), Color(0xFFFFF1E9), Color(0xFFBBA096)),
    JimPalette("forest", "Forest", Color(0xFF09130F), Color(0xFF14231B), Color(0xFF213529), Color(0xFF9BDD9A), Color(0xFFECF5EB), Color(0xFF91A997)),
    JimPalette("rose", "Rose", Color(0xFF190F16), Color(0xFF281923), Color(0xFF3B2533), Color(0xFFFFA8C8), Color(0xFFFFF0F5), Color(0xFFB99AA8)),
    JimPalette("mist", "Mist", Color(0xFFF0F4F7), Color(0xFFFFFFFF), Color(0xFFE0E9EF), Color(0xFF11697A), Color(0xFF15232B), Color(0xFF55707C), dark = false),
    JimPalette("sand", "Sand", Color(0xFFF5F0E7), Color(0xFFFFFCF5), Color(0xFFEAE0D0), Color(0xFF7D5C33), Color(0xFF2B241C), Color(0xFF706455), dark = false),
)

/** Screens use Material roles only, so every palette applies everywhere. */
@Composable
fun JimTheme(palette: JimPalette, content: @Composable () -> Unit) {
    val base = if (palette.dark) darkColorScheme() else lightColorScheme()
    val colors = base.copy(
        primary = palette.accent,
        onPrimary = if (palette.dark) palette.background else Color.White,
        secondaryContainer = palette.surfaceAlt,
        onSecondaryContainer = palette.accent,
        background = palette.background,
        onBackground = palette.text,
        surface = palette.background,
        onSurface = palette.text,
        surfaceVariant = palette.surfaceAlt,
        onSurfaceVariant = palette.muted,
        surfaceContainerLowest = palette.background,
        surfaceContainerLow = palette.surface,
        surfaceContainer = palette.surface,
        surfaceContainerHigh = palette.surface,
        surfaceContainerHighest = palette.surfaceAlt,
        outline = palette.muted,
        outlineVariant = palette.surfaceAlt,
    )
    val default = Typography()
    val type = default.copy(
        headlineMedium = default.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
        titleLarge = default.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = default.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
    MaterialTheme(colorScheme = colors, typography = type, content = content)
}
