package com.makebill.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComposeUITest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testDashboard_RendersCoreComponents() {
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
        
        // 5. Verify rendering and quantity adjusters
        composeTestRule.onNodeWithTag("DrugRow_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("DrugNameCell_1").assertTextEquals("Panadol")
        composeTestRule.onNodeWithTag("QtyCell_1", useUnmergedTree = true).assertTextEquals("10")

        // 6. Test quantity incrementer
        composeTestRule.onNodeWithTag("IncrementButton_1").performClick()
        composeTestRule.onNodeWithTag("QtyCell_1", useUnmergedTree = true).assertTextEquals("11")

        // 7. Test quantity decrementer
        composeTestRule.onNodeWithTag("DecrementButton_1").performClick()
        composeTestRule.onNodeWithTag("QtyCell_1", useUnmergedTree = true).assertTextEquals("10")

        // 8. Delete and verify reactive re-indexing
        composeTestRule.onNodeWithTag("DeleteButton_1").performClick()
        composeTestRule.onNodeWithTag("DrugRow_1").assertDoesNotExist()
    }
}
