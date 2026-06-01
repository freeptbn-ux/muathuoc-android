package com.makebill.android

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.makebill.android.data.local.AppDatabase
import com.makebill.android.data.network.DrugFetcher
import com.makebill.android.data.repository.DrugRepository
import com.makebill.android.ui.screens.DashboardScreen
import com.makebill.android.ui.viewmodel.DrugViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1280dp-h800dp-xhdpi")
class ComposeUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var db: AppDatabase
    private lateinit var repository: DrugRepository
    private lateinit var viewModel: DrugViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        repository = DrugRepository(db.drugDao(), testDispatcher)
        val fetcher = DrugFetcher(context)
        viewModel = DrugViewModel(repository, fetcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        db.close()
    }

    @Test
    fun testDashboard_RendersCoreComponents() {
        composeTestRule.setContent {
            DashboardScreen(
                viewModel = viewModel,
                onImportExcel = {},
                onExportExcel = {}
            )
        }
// Verify core elements are displayed successfully on launch
        composeTestRule.onNodeWithTag("AppTitle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("UrlInputField").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ParseUrlButton").assertIsDisplayed()
        composeTestRule.onNodeWithTag("TableContainer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ManualAddButton").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ClearAllButton").assertIsDisplayed()
    }

    @Test
    fun testManualAddAndReactiveControls() {
        composeTestRule.setContent {
            DashboardScreen(
                viewModel = viewModel,
                onImportExcel = {},
                onExportExcel = {}
            )
        }

        // 1. Ensure table is clean initially
        composeTestRule.onNodeWithTag("DrugRow_1").assertDoesNotExist()

        // 2. Open Manual Add Dialog
        composeTestRule.onNodeWithTag("ManualAddButton").performClick()
        
        // 3. Fill details
        composeTestRule.onNodeWithTag("InputDrugName").performTextReplacement("Panadol")
        composeTestRule.onNodeWithTag("InputBrand").performTextReplacement("GSK")
        composeTestRule.onNodeWithTag("InputQuyCach").performTextReplacement("Hộp")
        composeTestRule.onNodeWithTag("InputQuantity").performTextReplacement("10")
        
        // 4. Click Save
        composeTestRule.onNodeWithTag("DialogConfirmAddButton").performClick()
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        
        // 5. Verify rendering and quantity adjusters
        composeTestRule.onNodeWithTag("DrugRow_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("DrugNameCell_1").assertTextEquals("Panadol")
        composeTestRule.onNodeWithTag("QtyCell_1", useUnmergedTree = true).assertTextEquals("10")

        // 6. Test quantity incrementer
        composeTestRule.onNodeWithTag("IncrementButton_1").performClick()
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("QtyCell_1", useUnmergedTree = true).assertTextEquals("11")

        // 7. Test quantity decrementer
        composeTestRule.onNodeWithTag("DecrementButton_1").performClick()
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("QtyCell_1", useUnmergedTree = true).assertTextEquals("10")

        // 8. Delete and verify reactive re-indexing
        composeTestRule.onNodeWithTag("DeleteButton_1").performClick()
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("DrugRow_1").assertDoesNotExist()
    }
}
