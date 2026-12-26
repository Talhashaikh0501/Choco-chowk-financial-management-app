package com.chocochowk.admin

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchShowsApplicationIdentityAndFoundationScreen() {
        composeRule.onNodeWithText("C.C. Admin").assertIsDisplayed()
        composeRule
            .onNodeWithText("Your event business, clearly in control.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Phase 1 app shell").assertIsDisplayed()
    }
}
