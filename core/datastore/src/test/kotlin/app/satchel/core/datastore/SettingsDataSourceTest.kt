package app.satchel.core.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.satchel.core.model.IconStyle
import app.satchel.core.model.LauncherSettings
import com.google.common.truth.Truth.assertThat
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsDataSourceTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun TestScope.source() = SettingsDataSource(
        PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(folder.root, "test.preferences_pb")
        }
    )

    @Test
    fun defaultsMatchDesign() = runTest {
        assertThat(source().settings.first()).isEqualTo(LauncherSettings())
    }

    @Test
    fun pageCountIsClamped() = runTest {
        val source = source()
        source.setPageCount(99)
        assertThat(source.settings.first().pageCount).isEqualTo(LauncherSettings.MAX_PAGES)
        source.setPageCount(0)
        assertThat(source.settings.first().pageCount).isEqualTo(1)
    }

    @Test
    fun seededFlagPersists() = runTest {
        val source = source()
        assertThat(source.isSeeded()).isFalse()
        source.markSeeded()
        assertThat(source.isSeeded()).isTrue()
    }

    @Test
    fun customizationSettingsPersist() = runTest {
        val source = source()
        source.setIconStyle(IconStyle.ITEMS_AND_RETRO)
        source.setAutoSuggestIcons(false)
        source.setLeftHanded(true)
        source.setHaptics(false)
        source.setSoundEffects(true)
        source.setDefaultPage(2)
        assertThat(source.settings.first()).isEqualTo(
            LauncherSettings(
                iconStyle = IconStyle.ITEMS_AND_RETRO,
                autoSuggestIcons = false,
                leftHanded = true,
                haptics = false,
                soundEffects = true,
                defaultPage = 2
            )
        )
    }
}
