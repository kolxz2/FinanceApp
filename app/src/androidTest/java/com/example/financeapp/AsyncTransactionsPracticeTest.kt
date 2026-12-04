package com.example.financeapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.fetchSemanticsNodes
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AsyncTransactionsPracticeTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun exercise9() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.async_load)).performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Кофе: −250 ₽").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Кофе: −250 ₽").assertIsDisplayed()
    }

    @Test
    fun exercise10() {
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.async_simulate_error)).performClick()
        val message = "Не удалось загрузить операции. Попробуйте ещё раз."
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText(message).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText(message).assertIsDisplayed()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.async_retry)).performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Кофе: −250 ₽").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Кофе: −250 ₽").assertIsDisplayed()
    }
}