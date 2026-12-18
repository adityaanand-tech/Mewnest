package com.mewnest.pet.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mewnest.pet.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PetScreenUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun onboardingFeedAndNavigationWorkEndToEnd() {
        // Complete 3-step onboarding if shown on fresh install
        if (composeRule.onAllNodesWithText("Welcome to Mewnest (1 / 3)").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithText("Next").performClick()
            composeRule.onNodeWithText("Next").performClick()
            composeRule.onNodeWithText("Let's Play!").performClick()
        }

        composeRule.onNodeWithText("Hunger").assertIsDisplayed()
        composeRule.onNodeWithText("Happiness").assertIsDisplayed()
        composeRule.onNodeWithText("Energy").assertIsDisplayed()
        composeRule.onNodeWithText("Cleanliness").assertIsDisplayed()

        // Open Feed tray, choose Fish, and tap playfield/pet
        composeRule.onNodeWithContentDescription("Feed pet").performClick()
        composeRule.onNodeWithContentDescription("Feed Fish").assertIsDisplayed().performClick()
        composeRule.onNodeWithContentDescription("Your pet Mew").performClick()

        // Dismiss notification explanation dialog if Android 13+ triggers it after first feed
        if (composeRule.onAllNodesWithText("Not now").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithText("Not now").performClick()
        }

        // Open Pets selector and confirm 10 Cats / 10 Dogs tabs exist
        composeRule.onNodeWithContentDescription("Choose cat or dog preset").performClick()
        composeRule.onNodeWithText("Cats (10)").assertIsDisplayed()
        composeRule.onNodeWithText("Dogs (10)").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back to pet screen").performClick()
    }
}
