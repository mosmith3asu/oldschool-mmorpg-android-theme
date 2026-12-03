package app.satchel

import android.annotation.SuppressLint
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.satchel.feature.gate.GateSetupActivity
import app.satchel.feature.inventory.widget.WidgetHost
import app.satchel.feature.settings.SystemActions
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** The Home activity. Edge-to-edge over the system wallpaper; Home press returns to the inventory. */
@AndroidEntryPoint
class HomeActivity : ComponentActivity() {
    @Inject
    lateinit var widgetHost: WidgetHost

    private var homePresses by mutableIntStateOf(0)
    private var isDefaultHome by mutableStateOf(false)

    private val roleRequest = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        refreshHomeRole()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        addOnNewIntentListener { intent ->
            // Home pressed while we're already in front (not returning from another app).
            val broughtToFront = (intent.flags and Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT) != 0
            if (intent.hasCategory(Intent.CATEGORY_HOME) && hasWindowFocus() && !broughtToFront) homePresses++
        }
        setContent {
            HomeScreen(
                homePresses = homePresses,
                system = SystemActions(
                    isDefaultHome = isDefaultHome,
                    versionName = BuildConfig.VERSION_NAME,
                    onSetHome = ::requestHomeRole,
                    onSetWallpaper = ::openWallpaperPicker
                ),
                host = HostActions(
                    onExpandNotifications = { expandStatusBar(quickSettings = false) },
                    onExpandQuickSettings = { expandStatusBar(quickSettings = true) },
                    onPickWallpaper = ::pickWallpaper,
                    onGateSetup = ::openWallpaperPicker
                )
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshHomeRole()
    }

    private fun refreshHomeRole() {
        isDefaultHome = getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_HOME)
    }

    private fun requestHomeRole() {
        val roles = getSystemService(RoleManager::class.java)
        if (roles.isRoleAvailable(RoleManager.ROLE_HOME) && !roles.isRoleHeld(RoleManager.ROLE_HOME)) {
            roleRequest.launch(roles.createRequestRoleIntent(RoleManager.ROLE_HOME))
        }
    }

    /** Widget configure activities can only report back here; hand the result to the widget host. */
    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        widgetHost.onActivityResult(requestCode, resultCode)
    }

    /** The system wallpaper picker (any wallpaper), for the Wallpaper tab action. */
    private fun pickWallpaper() {
        runCatching { startActivity(Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), null)) }
    }

    /**
     * Pulls down the notification shade or Quick Settings. There is no public API for this;
     * like other launchers we call `StatusBarManager` reflectively with EXPAND_STATUS_BAR, and
     * do nothing if an OEM blocks it (ADR 0012).
     */
    @SuppressLint("WrongConstant", "PrivateApi", "DiscouragedPrivateApi")
    private fun expandStatusBar(quickSettings: Boolean) {
        runCatching {
            val service = getSystemService(STATUS_BAR_SERVICE)
            val method = if (quickSettings) "expandSettingsPanel" else "expandNotificationsPanel"
            Class.forName("android.app.StatusBarManager").getMethod(method).invoke(service)
        }
    }

    /** Options → lock screen: align the Play Now plaque, then apply the gate (live or still). */
    private fun openWallpaperPicker() {
        startActivity(Intent(this, GateSetupActivity::class.java))
    }

    private companion object {
        /** `Context.STATUS_BAR_SERVICE` is hidden; its value has been stable since API 1. */
        const val STATUS_BAR_SERVICE = "statusbar"
    }
}
