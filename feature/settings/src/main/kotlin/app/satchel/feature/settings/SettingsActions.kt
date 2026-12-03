package app.satchel.feature.settings

import app.satchel.core.model.IconStyle

/** Everything the Options panel can change. Implemented by [SettingsViewModel]; no-op in previews. */
@Suppress("TooManyFunctions") // One function per user intent (UDF events).
interface SettingsActions {
    fun setShowLabels(value: Boolean)

    fun setLockLayout(value: Boolean)

    fun setFrameStyle(id: String)

    fun addPage()

    fun removeLastPage()

    fun setDefaultPage(page: Int)

    fun setIconStyle(style: IconStyle)

    fun setAutoSuggestIcons(value: Boolean)

    fun setLeftHanded(value: Boolean)

    fun setHaptics(value: Boolean)

    fun setSoundEffects(value: Boolean)

    fun resetTabs()

    /** Does nothing; for previews and screenshot tests. */
    object None : SettingsActions {
        override fun setShowLabels(value: Boolean) = Unit

        override fun setLockLayout(value: Boolean) = Unit

        override fun setFrameStyle(id: String) = Unit

        override fun addPage() = Unit

        override fun removeLastPage() = Unit

        override fun setDefaultPage(page: Int) = Unit

        override fun setIconStyle(style: IconStyle) = Unit

        override fun setAutoSuggestIcons(value: Boolean) = Unit

        override fun setLeftHanded(value: Boolean) = Unit

        override fun setHaptics(value: Boolean) = Unit

        override fun setSoundEffects(value: Boolean) = Unit

        override fun resetTabs() = Unit
    }
}
