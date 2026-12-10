package com.example.ucp2.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Warna tema mode terang
private val LightColorScheme = lightColorScheme(
    primary = BiruTua,
    onPrimary = Color.White,
    primaryContainer = BiruMuda,
    onPrimaryContainer = BiruGelap,
    secondary = Oranye,
    onSecondary = Color.White,
    secondaryContainer = OranyeMuda,
    onSecondaryContainer = OranyeGelap,
    tertiary = Tosca,
    onTertiary = Color.White,
    background = LatarTerang,
    onBackground = TeksTerang,
    surface = LatarTerang,
    onSurface = TeksTerang,
    surfaceContainerHighest = KartuTerang,
    error = MerahTerjual,
    errorContainer = MerahMuda,
    onErrorContainer = MerahGelap
)

// Warna tema mode gelap
private val DarkColorScheme = darkColorScheme(
    primary = BiruTerang,
    onPrimary = BiruGelap,
    primaryContainer = BiruMalam,
    onPrimaryContainer = BiruMuda,
    secondary = OranyeTerang,
    onSecondary = OranyeGelap,
    secondaryContainer = OranyeMalam,
    onSecondaryContainer = OranyeMuda,
    tertiary = ToscaTerang,
    onTertiary = BiruGelap,
    background = LatarGelap,
    onBackground = TeksGelap,
    surface = LatarGelap,
    onSurface = TeksGelap,
    surfaceContainerHighest = KartuGelap,
    error = MerahTerjualTerang,
    errorContainer = MerahMalam,
    onErrorContainer = MerahMuda
)

@Composable
fun UCP2Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dimatikan agar warna aplikasi tidak diganti warna wallpaper (Android 12+)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
