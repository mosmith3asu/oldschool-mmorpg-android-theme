package app.satchel.core.data

import android.graphics.Rect
import app.satchel.core.model.ComponentKey

/** Starts apps and app-related system screens. */
interface AppLauncher {
    /** Launches [component]. Returns false if it couldn't be started (e.g. removed or profile paused). */
    fun launch(component: ComponentKey, sourceBounds: Rect? = null): Boolean

    /** Opens the system "App info" screen ("Examine"). */
    fun openAppInfo(component: ComponentKey): Boolean

    /** Asks the system to uninstall the app's package. */
    fun requestUninstall(component: ComponentKey): Boolean
}
