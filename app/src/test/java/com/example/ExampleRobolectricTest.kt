package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Firefly Flow", appName)
    }

    @Test
    fun `app launches to garden hub and navigates to level 1`() {
        composeTestRule.setContent {
            com.example.ui.theme.FireflyFlowTheme {
                FireflyFlowApp()
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Firefly Flow").assertIsDisplayed()
        composeTestRule.onNodeWithTag("continue_level_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("test_path_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("undo_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("restart_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hint_button").assertIsDisplayed()
    }
}
