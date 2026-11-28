package com.trendmaxx.remote.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.trendmaxx.remote.domain.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = AccentDark,
    onPrimary = Slate900,
    secondary = Slate700,
    onSecondary = Slate50,
    background = Slate900,
    onBackground = Slate50,
    surface = SurfaceDark,
    onSurface = Slate50,
    error = ErrorRed,
)

private val LightColorScheme = lightColorScheme(
    primary = Accent,
    onPrimary = Slate50,
    secondary = Mist,
    onSecondary = Slate900,
    background = SurfaceLight,
    onBackground = Slate900,
    surface = Slate50,
    onSurface = Slate900,
    error = ErrorRed,
)

@Composable
fun TrendMaxxRemoteTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Mantém os ícones da barra de status/navegação legíveis quando o tema escolhido
    // difere do tema do sistema (edge-to-edge).
    val context = LocalContext.current
    DisposableEffect(darkTheme) {
        context.findActivity()?.let { activity ->
            val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
        onDispose { }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
