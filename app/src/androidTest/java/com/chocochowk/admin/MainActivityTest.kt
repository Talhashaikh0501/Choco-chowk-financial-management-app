package com.chocochowk.admin

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dashboardLoadsWithoutInventingFinancialTotals() {
        composeRule.onNodeWithText("Your business overview").assertIsDisplayed()
        composeRule.onNodeWithText("NO EVENT DATA YET").assertIsDisplayed()
        composeRule.onNodeWithText(
            "This screen does not use demo figures.",
            substring = true
        ).assertIsDisplayed()
    }

    @Test
    fun bottomNavigationOpensTheMainWorkspaces() {
        composeRule.onNodeWithContentDescription("Open Events").performClick()
        composeRule.onNodeWithText("EVENT CREATION · PHASE 5").assertIsDisplayed()
        composeRule.onNodeWithText("Completed events").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Open Inventory").performClick()
        composeRule.onNodeWithText("INVENTORY · PHASE 8").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Open Shopping Lists").performClick()
        composeRule.onNodeWithText("SHOPPING LISTS · PHASE 7").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Open Reports").performClick()
        composeRule.onNodeWithText("REPORTS & EXPORTS · PHASE 11").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Open Home").performClick()
        composeRule.onNodeWithText("Your business overview").assertIsDisplayed()
    }
}
