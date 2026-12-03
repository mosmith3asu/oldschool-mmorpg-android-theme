package app.satchel.feature.gate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.satchel.core.designsystem.BodyText
import app.satchel.core.designsystem.LabelText
import app.satchel.core.designsystem.SatchelDimens
import app.satchel.core.designsystem.SatchelTheme
import app.satchel.core.designsystem.SearchField
import app.satchel.core.designsystem.StoneButton
import app.satchel.core.designsystem.StoneFrame
import app.satchel.core.designsystem.TitleText
import app.satchel.core.designsystem.pixelScaleFor
import app.satchel.wallpaper.scene.FlameMode
import app.satchel.wallpaper.scene.GateSettings
import app.satchel.wallpaper.scene.SensorPreset
import kotlin.math.roundToInt

/** Settings → Lock screen: align the Play Now box, pick flames and title, apply the gate. */
@Composable
fun GateSetupScreen(
    animate: Boolean,
    liveActive: Boolean,
    onOpenLivePicker: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GateSetupViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GateSetupContent(
        state = state,
        animate = animate,
        liveActive = liveActive,
        actions = GateSetupActions(
            onMoveBy = viewModel::moveBy,
            onPreset = viewModel::pickPreset,
            onFlames = viewModel::setFlames,
            onTitle = viewModel::setTitle,
            onSave = { viewModel.save() },
            onTest = { viewModel.save(test = true) },
            onApplyLive = {
                viewModel.saveForLive()
                onOpenLivePicker()
            },
            onApplyStill = { viewModel.applyStill() },
            onCancel = onClose
        ),
        modifier = modifier
    )
}

/** Everything the setup screen can ask for. Fractions are of the full screen. */
@Suppress("LongParameterList") // The screen's UDF events, bundled so the composables stay small.
class GateSetupActions(
    val onMoveBy: (Float, Float) -> Unit,
    val onPreset: (SensorPreset) -> Unit,
    val onFlames: (FlameMode) -> Unit,
    val onTitle: (String) -> Unit,
    val onSave: () -> Unit,
    val onTest: () -> Unit,
    val onApplyLive: () -> Unit,
    val onApplyStill: () -> Unit,
    val onCancel: () -> Unit
)

@Composable
fun GateSetupContent(
    state: GateSetupUiState,
    animate: Boolean,
    liveActive: Boolean,
    actions: GateSetupActions,
    modifier: Modifier = Modifier
) {
    var controlsShown by rememberSaveable { mutableStateOf(true) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val widthPx = constraints.maxWidth
        val heightPx = constraints.maxHeight
        SatchelTheme(pixelScale = pixelScaleFor(widthPx)) {
            GatePreview(
                settings = state.settings,
                animate = animate,
                onDrag = { dx, dy -> actions.onMoveBy(dx / widthPx, dy / heightPx) },
                modifier = Modifier.fillMaxSize()
            )
            Column(
                modifier = Modifier
                    .safeDrawingPadding()
                    .padding(SatchelDimens.Space2)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)
            ) {
                if (controlsShown) {
                    StoneFrame(Modifier.fillMaxWidth().heightIn(max = maxHeight * CONTROLS_MAX_HEIGHT)) {
                        Controls(state, liveActive, animate, actions, widthPx, heightPx, onHide = {
                            controlsShown =
                                false
                        })
                    }
                } else {
                    StoneButton(stringResource(R.string.show_controls), onClick = { controlsShown = true })
                }
            }
        }
    }
}

@Composable
private fun Controls(
    state: GateSetupUiState,
    liveActive: Boolean,
    animate: Boolean,
    actions: GateSetupActions,
    widthPx: Int,
    heightPx: Int,
    onHide: () -> Unit
) {
    val settings = state.settings
    val onePx = with(LocalDensity.current) { 1.dp.toPx() }
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(SatchelDimens.Space3),
        verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TitleText(stringResource(R.string.align_title), modifier = Modifier.weight(1f))
            StoneButton(stringResource(R.string.hide_controls), onClick = onHide)
        }
        BodyText(stringResource(R.string.align_help))

        LabelText(stringResource(R.string.your_phone).uppercase())
        SensorPreset.entries.forEach { preset ->
            Choice(stringResource(preset.label()), selected = settings.presetId == preset.id) {
                actions.onPreset(preset)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
            Nudge("▲", stringResource(R.string.nudge_up), Modifier.weight(1f)) {
                actions.onMoveBy(0f, -onePx / heightPx)
            }
            Nudge("▼", stringResource(R.string.nudge_down), Modifier.weight(1f)) {
                actions.onMoveBy(0f, onePx / heightPx)
            }
            Nudge("◀", stringResource(R.string.nudge_left), Modifier.weight(1f)) {
                actions.onMoveBy(-onePx / widthPx, 0f)
            }
            Nudge("▶", stringResource(R.string.nudge_right), Modifier.weight(1f)) {
                actions.onMoveBy(onePx / widthPx, 0f)
            }
        }
        LabelText(
            stringResource(
                R.string.readout,
                (settings.sensorY * PERCENT).roundToInt(),
                (settings.sensorX * PERCENT).roundToInt()
            ),
            color = SatchelTheme.colors.textParchment,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        if (SensorPreset.byId(settings.presetId).sensorY != null) {
            LabelText(stringResource(R.string.readout_guide), color = SatchelTheme.colors.textMuted)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
            StoneButton(stringResource(R.string.cancel), onClick = actions.onCancel, modifier = Modifier.weight(1f))
            StoneButton(stringResource(R.string.test_it), onClick = actions.onTest, modifier = Modifier.weight(1f))
            StoneButton(stringResource(R.string.save), onClick = actions.onSave, modifier = Modifier.weight(1f))
        }
        state.message?.let { Message(it) }

        LookSection(settings, animate, actions)
        ApplySection(liveActive, actions)
    }
}

@Composable
private fun LookSection(settings: GateSettings, animate: Boolean, actions: GateSetupActions) {
    Column(verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
        LabelText(stringResource(R.string.flames).uppercase())
        Row(horizontalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
            FLAME_CHOICES.forEach { (mode, label) ->
                Choice(
                    stringResource(label),
                    selected = settings.flames == mode,
                    onSelect = { actions.onFlames(mode) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (!animate) LabelText(stringResource(R.string.flames_reduced_motion), color = SatchelTheme.colors.textMuted)

        LabelText(stringResource(R.string.gate_title).uppercase())
        SearchField(
            value = settings.title,
            onValueChange = actions.onTitle,
            placeholder = stringResource(app.satchel.wallpaper.R.string.gate_default_title),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ApplySection(liveActive: Boolean, actions: GateSetupActions) {
    Column(verticalArrangement = Arrangement.spacedBy(SatchelDimens.Space2)) {
        LabelText(stringResource(R.string.apply_title).uppercase())
        if (liveActive) BodyText(stringResource(R.string.live_active), color = SatchelTheme.colors.textGold)
        StoneButton(
            stringResource(R.string.apply_live),
            onClick = actions.onApplyLive,
            modifier = Modifier.fillMaxWidth()
        )
        LabelText(stringResource(R.string.apply_live_help), color = SatchelTheme.colors.textMuted)
        StoneButton(
            stringResource(R.string.apply_still),
            onClick = actions.onApplyStill,
            modifier = Modifier.fillMaxWidth()
        )
        LabelText(stringResource(R.string.apply_still_help), color = SatchelTheme.colors.textMuted)
    }
}

@Composable
private fun Message(message: GateMessage) {
    val text = when (message) {
        GateMessage.SAVED -> R.string.saved
        GateMessage.TEST -> R.string.test_hint
        GateMessage.STILL_DONE -> R.string.still_done
        GateMessage.STILL_FAILED -> R.string.still_failed
    }
    BodyText(
        stringResource(text),
        color = SatchelTheme.colors.textGold,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
private fun Nudge(symbol: String, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    StoneButton(symbol, onClick = onClick, modifier = modifier.semantics { contentDescription = description })
}

@Composable
private fun Choice(label: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = SatchelDimens.Space2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BodyText(if (selected) "◆" else "◇", color = SatchelTheme.colors.textGold)
        BodyText(label, modifier = Modifier.padding(start = SatchelDimens.Space2))
    }
}

private fun SensorPreset.label(): Int = when (this) {
    SensorPreset.IN_DISPLAY_LOW -> R.string.preset_udfps_low
    SensorPreset.IN_DISPLAY_HIGH -> R.string.preset_udfps_mid
    SensorPreset.NO_IN_DISPLAY -> R.string.preset_side
}

private val FLAME_CHOICES = listOf(
    FlameMode.ON to R.string.flames_on,
    FlameMode.LOW_POWER to R.string.flames_low,
    FlameMode.OFF to R.string.flames_off
)

private const val CONTROLS_MAX_HEIGHT = 0.55f
private const val PERCENT = 100

@Preview
@Composable
private fun GateSetupPreview() {
    SatchelTheme {
        GateSetupContent(
            state = GateSetupUiState(loaded = true),
            animate = false,
            liveActive = false,
            actions = GateSetupActions({ _, _ -> }, {}, {}, {}, {}, {}, {}, {}, {})
        )
    }
}
