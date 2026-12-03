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
class HomeItemDaoTest {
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
    fun replaceAllSwapsTheWholeLayoutAtomically() = runTest {
        val dao = database.homeItemDao()
        val a = HomeItemEntity(page = 0, slotIndex = 0, type = HomeItemEntity.TYPE_APP, packageName = "a")
        val b = HomeItemEntity(page = 0, slotIndex = 1, type = HomeItemEntity.TYPE_APP, packageName = "b")
        dao.replaceAll(listOf(a, b))
        // A swap writes both rows at once; the (page, slot) key never collides mid-way.
        dao.replaceAll(listOf(a.copy(slotIndex = 1), b.copy(slotIndex = 0)))

        assertThat(dao.observeAll().first().map { it.packageName }).containsExactly("b", "a").inOrder()
    }

    @Test
    fun tabsReplaceAll() = runTest {
        val dao = database.tabDao()
        dao.replaceAll(listOf(TabEntity("TOP", 0, TabEntity.KIND_PANEL, "INVENTORY")))
        assertThat(dao.count()).isEqualTo(1)
        dao.replaceAll(emptyList())
        assertThat(dao.count()).isEqualTo(0)
    }
}
