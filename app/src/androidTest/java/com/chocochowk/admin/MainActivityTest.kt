package com.chocochowk.admin

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dashboardShowsDatabaseDrivenEventSummary() {
        composeRule.onNodeWithText("Your business overview").assertIsDisplayed()
        composeRule.onNodeWithText("Financial snapshot").assertIsDisplayed()
        composeRule.onNodeWithText("Quick access").assertIsDisplayed()
    }

    @Test
    fun eventsScreenOpensCreateEventDialog() {
        composeRule.onNodeWithContentDescription("Open Events").performClick()
        composeRule.onNodeWithText("Your events").assertIsDisplayed()
        composeRule.onNodeWithText("New event").performClick()
        composeRule.onNodeWithText("Create event").assertIsDisplayed()
        composeRule.onNodeWithText("Event name *").assertIsDisplayed()
    }

    @Test
    fun inventoryShoppingAndReportsScreensAreReachable() {
        composeRule.onNodeWithContentDescription("Open Inventory").performClick()
        composeRule.onNodeWithText("Inventory").assertIsDisplayed()
        composeRule.onNodeWithText("ADD INVENTORY ITEM").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Open Shopping Lists").performClick()
        composeRule.onNodeWithText("Shopping lists").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Open Reports").performClick()
        composeRule.onNodeWithText("Financial reports").assertIsDisplayed()
        composeRule.onNodeWithText("All events").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Backup & recovery").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Back up all app data").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Restore from backup").performScrollTo().assertIsDisplayed()
    }
}
