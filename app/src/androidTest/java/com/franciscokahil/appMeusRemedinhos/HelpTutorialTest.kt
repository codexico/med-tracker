package com.franciscokahil.appMeusRemedinhos

import android.Manifest
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.printToString
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import com.franciscokahil.appMeusRemedinhos.data.local.AppDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement

@RunWith(AndroidJUnit4::class)
class HelpTutorialTest {

    private val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val cleanStateRule = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                val context = InstrumentationRegistry.getInstrumentation().targetContext
                context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit().clear().commit()
                runBlocking<Unit> {
                    val db = AppDatabase.getDatabase(context)
                    db.eventDao().deleteAll()
                    db.medicationDao().deleteAll()
                    db.doseHistoryDao().deleteAll()
                }
                base.evaluate()
            }
        }
    }

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(cleanStateRule)
        .around(grantPermissionRule)
        .around(composeTestRule)

    private fun waitForText(text: String, timeoutMillis: Long = 10000) {
        composeTestRule.waitUntil(timeoutMillis = timeoutMillis) {
            runCatching {
                composeTestRule.onNodeWithText(text, substring = false).assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeTestRule.waitForIdle()
    }

    private fun waitForTutorialStep(
        stepNumber: Int,
        title: String,
        timeoutMillis: Long = 10000,
    ) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val indicatorText = context.getString(R.string.help_step_indicator, stepNumber, 7)
        var lastError: Throwable? = null
        try {
            composeTestRule.waitUntil(timeoutMillis = timeoutMillis) {
                try {
                    composeTestRule.onNodeWithTag("help_step_indicator").assertTextEquals(indicatorText)
                    composeTestRule.onNodeWithText(title, substring = false).assertIsDisplayed()
                    if (stepNumber > 1) {
                        composeTestRule.onNodeWithTag("help_prev_button").assertIsDisplayed()
                    }
                    true
                } catch (t: Throwable) {
                    lastError = t
                    false
                }
            }
        } catch (e: Throwable) {
            val tree = composeTestRule.onRoot(useUnmergedTree = true).printToString()
            throw AssertionError(
                "Timed out waiting for step $stepNumber ('$title'). Last error: ${lastError?.message}\nSemantics tree:\n$tree",
                lastError ?: e,
            )
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun testOpenHelpFromEmptyStateAndCompleteAllSteps() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithTag("empty_state").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_help_button").performClick()

        waitForTutorialStep(1, context.getString(R.string.help_step_choose_title))

        composeTestRule.onNodeWithTag("help_next_button").performClick()
        waitForTutorialStep(2, context.getString(R.string.help_step_save_title))

        composeTestRule.onNodeWithTag("help_next_button").performClick()
        waitForTutorialStep(3, context.getString(R.string.help_step_time_title))

        composeTestRule.onNodeWithTag("help_next_button").performClick()
        waitForTutorialStep(4, context.getString(R.string.help_step_meds_title))

        composeTestRule.onNodeWithTag("help_next_button").performClick()
        waitForTutorialStep(5, context.getString(R.string.help_step_stock_title))

        composeTestRule.onNodeWithTag("help_next_button").performClick()
        waitForTutorialStep(6, context.getString(R.string.help_step_daily_title))

        composeTestRule.onNodeWithTag("help_next_button").performClick()
        waitForTutorialStep(7, context.getString(R.string.help_step_notifications_title))

        composeTestRule.onNodeWithTag("help_done_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodesWithText(context.getString(R.string.onboarding_empty_title))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithTag("empty_state").assertIsDisplayed()
    }

    @Test
    fun testOpenHelpFromDashboardTopBarAndUseTopicChips() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithTag("help_button").performClick()
        waitForTutorialStep(1, context.getString(R.string.help_step_choose_title))

        composeTestRule.onNodeWithTag("help_topic_row").performScrollToIndex(4)
        composeTestRule.onNodeWithTag("help_topic_chip_4").performClick()
        waitForTutorialStep(5, context.getString(R.string.help_step_stock_title))

        composeTestRule.onNodeWithTag("help_prev_button").performClick()
        waitForTutorialStep(4, context.getString(R.string.help_step_meds_title))

        composeTestRule.onNodeWithTag("help_close_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodesWithText(context.getString(R.string.onboarding_empty_title))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithTag("empty_state").assertIsDisplayed()
    }

    @Test
    fun testOpenContextualHelpFromInventoryScreen() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithContentDescription("Stock", substring = true).performClick()
        waitForText(context.getString(R.string.stock_management_title))

        composeTestRule.onNodeWithTag("help_button").performClick()
        waitForTutorialStep(5, context.getString(R.string.help_step_stock_title))

        composeTestRule.onNodeWithTag("help_back_button").performClick()
        waitForText(context.getString(R.string.stock_management_title))
    }
}
