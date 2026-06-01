package com.makebill.android

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.makebill.android.data.local.AppDatabase
import com.makebill.android.data.local.DrugDao
import com.makebill.android.data.local.DrugEntity
import com.makebill.android.data.model.DrugItem
import com.makebill.android.data.network.DrugFetcher
import com.makebill.android.data.repository.DrugRepository
import com.makebill.android.ui.viewmodel.DrugViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class DrugViewModelTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: DrugDao
    private lateinit var repository: DrugRepository
    private lateinit var viewModel: DrugViewModel

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        dao = db.drugDao()
        repository = DrugRepository(dao, testDispatcher)
        val fetcher = DrugFetcher(context)
        viewModel = DrugViewModel(repository, fetcher)
    }

    @After
    @Throws(IOException::class)
    fun tearDown() {
        Dispatchers.resetMain()
        db.close()
    }

    @Test
    fun testRoomDao_BasicInsertAndQuery() = testScope.runTest {
        val entity = DrugEntity(stt = 1, name = "Panadol", brand = "GSK", quyCach = "Hộp", quantity = 10)
        dao.insert(entity)
        val list = dao.getAllDrugs()
        assertEquals(1, list.size)
        assertEquals("Panadol", list[0].name)
    }

    @Test
    fun testViewModel_AddMultipleDrugs_IncrementsSTT() = testScope.runTest {
        backgroundScope.launch { viewModel.drugList.collect {} }
        viewModel.addDrug("Panadol", "GSK", "Hộp", 10)
        viewModel.addDrug("Decolgen", "United Pharma", "Vỉ", 5)
        advanceUntilIdle()

        val list = viewModel.drugList.value
        assertEquals(2, list.size)
        assertEquals(1, list[0].stt)
        assertEquals("Panadol", list[0].name)
        assertEquals(2, list[1].stt)
        assertEquals("Decolgen", list[1].name)
    }

    @Test
    fun testViewModel_DeleteMiddleDrug_ReindexesCorrectly() = testScope.runTest {
        backgroundScope.launch { viewModel.drugList.collect {} }
        viewModel.addDrug("Drug 1", "Brand 1", "Quy Cach 1", 1)
        viewModel.addDrug("Drug 2", "Brand 2", "Quy Cach 2", 2)
        viewModel.addDrug("Drug 3", "Brand 3", "Quy Cach 3", 3)
        viewModel.addDrug("Drug 4", "Brand 4", "Quy Cach 4", 4)
        viewModel.addDrug("Drug 5", "Brand 5", "Quy Cach 5", 5)
        advanceUntilIdle()

        var list = viewModel.drugList.value
        assertEquals(5, list.size)

        // Find itemId of "Drug 3" (STT 3)
        val targetId = list.first { it.name == "Drug 3" }.id

        viewModel.deleteDrug(targetId)
        advanceUntilIdle()

        list = viewModel.drugList.value
        assertEquals(4, list.size)
        // Verify remaining items are re-indexed: STT 1, 2, 3, 4 sequentially
        assertEquals(1, list[0].stt)
        assertEquals("Drug 1", list[0].name)
        assertEquals(2, list[1].stt)
        assertEquals("Drug 2", list[1].name)
        assertEquals(3, list[2].stt)
        assertEquals("Drug 4", list[2].name) // Originally STT 4, now 3
        assertEquals(4, list[3].stt)
        assertEquals("Drug 5", list[3].name) // Originally STT 5, now 4
    }

    @Test
    fun testViewModel_IncrementDecrementQuantity() = testScope.runTest {
        backgroundScope.launch { viewModel.drugList.collect {} }
        viewModel.addDrug("Drug A", "Brand A", "Quy Cach A", 2)
        advanceUntilIdle()

        var list = viewModel.drugList.value
        assertEquals(1, list.size)
        val id = list[0].id
        assertEquals(2, list[0].quantity)

        viewModel.incrementQuantity(id)
        advanceUntilIdle()
        list = viewModel.drugList.value
        assertEquals(3, list[0].quantity)

        viewModel.decrementQuantity(id)
        advanceUntilIdle()
        list = viewModel.drugList.value
        assertEquals(2, list[0].quantity)

        viewModel.decrementQuantity(id)
        advanceUntilIdle()
        list = viewModel.drugList.value
        assertEquals(1, list[0].quantity)

        // Decrementing when quantity is 1 should not go below 1
        viewModel.decrementQuantity(id)
        advanceUntilIdle()
        list = viewModel.drugList.value
        assertEquals(1, list[0].quantity)
    }

    @Test
    fun testViewModel_UpdateQuantity() = testScope.runTest {
        backgroundScope.launch { viewModel.drugList.collect {} }
        viewModel.addDrug("Drug B", "Brand B", "Quy Cach B", 5)
        advanceUntilIdle()

        var list = viewModel.drugList.value
        val id = list[0].id

        viewModel.updateQuantity(id, 10)
        advanceUntilIdle()
        list = viewModel.drugList.value
        assertEquals(10, list[0].quantity)

        viewModel.updateQuantity(id, 0) // Should cap to 1
        advanceUntilIdle()
        list = viewModel.drugList.value
        assertEquals(1, list[0].quantity)
    }

    @Test
    fun testViewModel_ImportFromList_ReindexesCorrectly() = testScope.runTest {
        backgroundScope.launch { viewModel.drugList.collect {} }
        val importList = listOf(
            DrugItem(stt = 99, name = "Imported 1", brand = "B1", quyCach = "Q1", quantity = 100),
            DrugItem(stt = 100, name = "Imported 2", brand = "B2", quyCach = "Q2", quantity = 200)
        )

        viewModel.importFromList(importList)
        advanceUntilIdle()

        val list = viewModel.drugList.value
        assertEquals(2, list.size)
        assertEquals(1, list[0].stt)
        assertEquals("Imported 1", list[0].name)
        assertEquals(2, list[1].stt)
        assertEquals("Imported 2", list[1].name)
    }
}
