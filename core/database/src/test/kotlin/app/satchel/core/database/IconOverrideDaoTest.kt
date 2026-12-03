package app.satchel.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IconOverrideDaoTest {
    private lateinit var database: SatchelDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SatchelDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun oneChoicePerAppAndUser() = runTest {
        val dao = database.iconOverrideDao()
        val letter = IconOverrideEntity("pkg", "Main", 0, IconOverrideEntity.KIND_ITEM, "sealed_letter")
        dao.upsert(letter)
        dao.upsert(letter.copy(kind = IconOverrideEntity.KIND_RETRO, iconId = null))
        dao.upsert(letter.copy(userSerial = 10))

        val rows = dao.observeAll().first()
        assertThat(rows).hasSize(2)
        assertThat(rows.single { it.userSerial == 0L }.kind).isEqualTo(IconOverrideEntity.KIND_RETRO)
    }

    @Test
    fun uninstallRemovesThatPackagesChoices() = runTest {
        val dao = database.iconOverrideDao()
        dao.upsert(IconOverrideEntity("gone", "A", 0, IconOverrideEntity.KIND_APP))
        dao.upsert(IconOverrideEntity("gone", "B", 0, IconOverrideEntity.KIND_APP))
        dao.upsert(IconOverrideEntity("kept", "A", 0, IconOverrideEntity.KIND_APP))
        dao.deletePackage("gone", 0)
        dao.delete("kept", "A", 0)

        assertThat(dao.observeAll().first()).isEmpty()
    }
}
