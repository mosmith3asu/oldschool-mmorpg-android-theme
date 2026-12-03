package app.satchel.feature.gate

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.satchel.core.designsystem.SatchelMotion
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.wallpaper.GateRenderer
import app.satchel.wallpaper.gateWords
import app.satchel.wallpaper.scene.FlameMode
import app.satchel.wallpaper.scene.GateSettings
import app.satchel.wallpaper.scene.SensorPreset
import app.satchel.wallpaper.tokenGatePalette
import kotlinx.coroutines.delay

/**
 * The gate exactly as the wallpaper draws it (same [GateRenderer]), filling the screen.
 * Dragging anywhere moves the Play Now panel. The dashed ring marks the preset's typical
 * sensor spot as a guide.
 */
@Composable
fun GatePreview(
    settings: GateSettings,
    animate: Boolean,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember { GateRenderer(tokenGatePalette()) }
    DisposableEffect(renderer) { onDispose { renderer.release() } }
    val words = remember(settings, context) { gateWords(context, settings) }
    val drag by rememberUpdatedState(onDrag)
    var frame by remember { mutableIntStateOf(0) }
    if (animate && settings.flames != FlameMode.OFF) {
        val lowPower = settings.flames == FlameMode.LOW_POWER
        val fps = if (lowPower) SatchelMotion.FLAMES_FPS_LOW_POWER else SatchelMotion.FLAMES_FPS_NORMAL
        LaunchedEffect(fps) {
            while (true) {
                delay(MILLIS_PER_SECOND / fps)
                renderer.step()
                frame++
            }
        }
    }
    val guide = SensorPreset.byId(settings.presetId).sensorY
    val gold = SatchelTheme.colors.textGold
    val description = stringResource(R.string.preview_description)
    Box(modifier.semantics { contentDescription = description }) {
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, amount ->
                        change.consume()
                        drag(amount.x, amount.y)
                    }
                }
        ) {
            frame.let { } // redraw on every animation frame
            renderer.resize(size.width.toInt(), size.height.toInt())
            renderer.update(settings, words)
            drawIntoCanvas { renderer.draw(it.nativeCanvas) }
            if (guide != null) {
                drawCircle(
                    color = gold,
                    radius = GUIDE_RADIUS.dp.toPx(),
                    center = Offset(size.width / 2, size.height * guide),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH, DASH))
                    )
                )
            }
        }
    }
}

private const val MILLIS_PER_SECOND = 1000L
private const val GUIDE_RADIUS = 30
private const val DASH = 12f
