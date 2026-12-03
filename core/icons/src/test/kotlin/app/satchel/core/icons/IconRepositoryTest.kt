package app.satchel.core.icons

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.satchel.core.model.ActionId
import app.satchel.core.model.PanelId
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IconRepositoryTest {
    private val repository = IconRepository(ApplicationProvider.getApplicationContext<Context>())

    @Test
    fun everyCatalogEntryShipsAndHasItsArtSize() = runTest {
        assertThat(repository.catalog).isNotEmpty()
        repository.catalog.forEach { entry ->
            val bitmap = repository.bitmap(entry.id)
            assertThat(bitmap).isNotNull()
            val size = if (entry.kind == IconEntry.Kind.ITEM) 32 else 26
            assertThat(bitmap!!.width).isEqualTo(size)
            assertThat(bitmap.height).isEqualTo(size)
        }
    }

    @Test
    fun everyPanelAndActionHasATabIcon() {
        PanelId.entries.forEach { assertThat(repository.entry(TabIcons.panel(it))).isNotNull() }
        ActionId.entries.forEach { assertThat(repository.entry(TabIcons.action(it))).isNotNull() }
    }
}
