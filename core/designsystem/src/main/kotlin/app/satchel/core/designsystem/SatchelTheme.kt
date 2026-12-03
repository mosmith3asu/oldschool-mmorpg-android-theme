package app.satchel.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalSatchelColors = staticCompositionLocalOf { DefaultSatchelColors }

/** Root of the custom design system. Not Material-styled (ADR 0004). */
@Composable
fun SatchelTheme(colors: SatchelColors = DefaultSatchelColors, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSatchelColors provides colors, content = content)
}

object SatchelTheme {
    val colors: SatchelColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSatchelColors.current
}
