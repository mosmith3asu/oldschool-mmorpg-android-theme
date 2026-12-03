package app.satchel.feature.gate

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.satchel.wallpaper.LockScreenWallpaper
import app.satchel.wallpaper.animationsRemoved
import dagger.hilt.android.AndroidEntryPoint

/**
 * Settings → Lock screen. Full screen and edge to edge, so the preview lines up 1:1 with the
 * real lock screen while the user aligns the Play Now box with their fingerprint icon.
 */
@AndroidEntryPoint
class GateSetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            GateSetupScreen(
                animate = !animationsRemoved(this),
                liveActive = LockScreenWallpaper.isLiveGateActive(this),
                onOpenLivePicker = { LockScreenWallpaper.openLivePicker(this) },
                onClose = ::finish
            )
        }
    }
}
