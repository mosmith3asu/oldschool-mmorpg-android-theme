package app.satchel.core.data

import android.graphics.Bitmap
import app.satchel.core.model.ComponentKey

/** Loads (badged) system app icons as bitmaps, cached in memory. */
interface AppIconLoader {
    suspend fun load(component: ComponentKey, sizePx: Int): Bitmap?
}
