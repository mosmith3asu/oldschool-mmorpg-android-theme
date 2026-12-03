package app.satchel.core.designsystem

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback

/** Moments that can click or buzz (DESIGN.md §4 and §7.4). */
enum class Cue {
    /** An app was opened from a slot or tab. */
    USE,

    /** A tab switched panels. */
    TAB,

    /** A long-press opened a menu or picked up an item. */
    MENU,

    /** A dragged item moved over a new slot. */
    SNAP,

    /** A dragged item was dropped into a slot. */
    DROP,

    /** An item was removed from the inventory. */
    REMOVE
}

/**
 * Plays the sound and haptic for a [Cue], as the Sound effects and Haptics settings allow.
 * Never the only feedback: every cue goes with a visible change (DESIGN.md §6).
 */
@Stable
fun interface SatchelFeedback {
    fun perform(cue: Cue)

    companion object {
        /** Silent and still; the default for previews and tests. */
        val None = SatchelFeedback { }
    }
}

/** Feedback for the current screen. The launcher shell provides it from the user's settings. */
val LocalSatchelFeedback = staticCompositionLocalOf { SatchelFeedback.None }

/**
 * Feedback that follows the [sounds] and [haptics] settings. Sounds also stay quiet whenever
 * the phone is in silent or vibrate mode.
 */
@Composable
fun rememberSatchelFeedback(sounds: Boolean, haptics: Boolean): SatchelFeedback {
    val context = LocalContext.current.applicationContext
    val hapticFeedback = LocalHapticFeedback.current
    val effects = remember(context, sounds) { if (sounds) SoundEffects(context) else null }
    DisposableEffect(effects) {
        onDispose { effects?.release() }
    }
    return remember(effects, haptics, hapticFeedback) {
        SatchelFeedback { cue ->
            if (haptics) cue.haptic?.let(hapticFeedback::performHapticFeedback)
            effects?.play(cue)
        }
    }
}

/** Haptics: light tick on slot snap, heavier on drop and remove (DESIGN.md §4). */
private val Cue.haptic: HapticFeedbackType?
    get() = when (this) {
        Cue.USE, Cue.TAB -> null
        Cue.MENU -> HapticFeedbackType.LongPress
        Cue.SNAP -> HapticFeedbackType.SegmentTick
        Cue.DROP -> HapticFeedbackType.Confirm
        Cue.REMOVE -> HapticFeedbackType.Reject
    }

/** Our synthesized sounds (design/tools/sfx.py) on a small [SoundPool]. */
private class SoundEffects(context: Context) {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val pool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val sounds: Map<Cue, Int> = SOUND_FILES.mapValues { (_, res) -> pool.load(context, res, 1) }

    fun play(cue: Cue) {
        val id = sounds[cue] ?: return
        // Never in silent or vibrate mode (DESIGN.md §5).
        if (audio?.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        pool.play(id, VOLUME, VOLUME, 1, 0, 1f)
    }

    fun release() = pool.release()

    private companion object {
        const val MAX_STREAMS = 2
        const val VOLUME = 0.6f
        val SOUND_FILES = mapOf(
            Cue.USE to R.raw.sfx_use,
            Cue.TAB to R.raw.sfx_tab,
            Cue.DROP to R.raw.sfx_move,
            Cue.REMOVE to R.raw.sfx_remove
        )
    }
}
