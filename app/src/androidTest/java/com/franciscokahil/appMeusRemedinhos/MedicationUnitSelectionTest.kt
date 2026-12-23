package com.franciscokahil.appMeusRemedinhos

import android.Manifest
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import com.franciscokahil.appMeusRemedinhos.data.local.AppDatabase
import com.franciscokahil.appMeusRemedinhos.data.local.MedicationUnit
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class MedicationUnitSelectionTest {

    private val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.POST_NOTIFICATIONS
    )

    private val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val cleanStateRule = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                val context = InstrumentationRegistry.getInstrumentation().targetContext
                context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit().clear().commit()
                runBlocking {
                    val db = AppDatabase.getDatabase(context)
                    db.eventDao().deleteAll()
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

    private fun addAndExpandEvent(title: String) {
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        val otherText = targetContext.getString(R.string.preset_other)

        composeTestRule.onNodeWithTag("add_event_fab").performClick()
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodesWithTag("fab_menu_presets", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNode(
            hasText(otherText, substring = true) and hasAnyAncestor(hasTestTag("fab_menu_presets")),
            useUnmergedTree = true,
        ).performClick()
        composeTestRule.onNodeWithTag("edit_event_title_input").performTextInput(title)
        composeTestRule.onNodeWithTag("confirm_add_event").performClick()
        composeTestRule.waitUntil(10000) {
            composeTestRule.onAllNodesWithText(title, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onAllNodesWithText(title, substring = true).onFirst().performClick()
    }

    @Test
    fun testSelectWalkWithoutQuantityPersistsIdAndRestoresOnEdit() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val eventTitle = "Manha Caminhada"
        val itemName = "Caminhada Parque"
        val walkLabel = context.getString(R.string.unit_walk)

        addAndExpandEvent(eventTitle)

        composeTestRule.onNodeWithTag("medication_input").performTextInput(itemName)
        composeTestRule.onNodeWithTag("unit_dropdown_field").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("unit_option_walk").performScrollTo().performClick()

        composeTestRule.onNodeWithTag("unit_dropdown_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("clear_unit_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("add_medication_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("save_event_button").performClick()
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodesWithTag("save_event_button").fetchSemanticsNodes().isEmpty()
        }

        runBlocking {
            val db = AppDatabase.getDatabase(context)
            val savedMed = db.medicationDao().getMedicationByName(itemName)
            assertEquals(MedicationUnit.WALK.storageId, savedMed?.dosageUnit)
        }

        composeTestRule.onAllNodesWithText(itemName, substring = true).onFirst().assertIsDisplayed()

        composeTestRule.onNodeWithTag("edit_event_button").performClick()
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodesWithTag("medication_chip_0").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("medication_chip_0").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("unit_dropdown_field").performScrollTo()
        composeTestRule.onNodeWithText(walkLabel).assertIsDisplayed()
        composeTestRule.onNodeWithTag("clear_unit_button").assertIsDisplayed()
    }

    @Test
    fun testClearSelectedUnitViaCloseButtonAndNoneOption() {
        addAndExpandEvent("Limpar Unidade")

        // Clear using inline close button
        composeTestRule.onNodeWithTag("unit_dropdown_field").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("unit_option_walk").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("clear_unit_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("clear_unit_button").assertDoesNotExist()

        // Clear using explicit "No unit" option at top of dropdown
        composeTestRule.onNodeWithTag("unit_dropdown_field").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("unit_option_capsule").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("clear_unit_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("unit_dropdown_field").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("unit_option_none").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("clear_unit_button").assertDoesNotExist()
    }

    @Test
    fun testUnitSelectorMatchesQuantityFieldHeight() {
        addAndExpandEvent("Altura Campos")

        composeTestRule.onNodeWithTag("unit_dropdown_field").performScrollTo().assertIsDisplayed()
        val qtyBounds = composeTestRule.onNodeWithTag("quantity_input").fetchSemanticsNode().boundsInRoot
        val unitBounds = composeTestRule.onNodeWithTag("unit_dropdown_field").fetchSemanticsNode().boundsInRoot

        assertTrue(
            "Expected single-line unit field height (${unitBounds.height}) to match quantity height (${qtyBounds.height})",
            abs(qtyBounds.height - unitBounds.height) <= 2f,
        )
    }

    @Test
    fun testManageStockButtonVisibleOnlyWhenMedicationsPresent() {
        addAndExpandEvent("Estoque Condicional")

        // Hidden when event has no medications and input is blank
        composeTestRule.onNodeWithTag("manage_stock_button").assertDoesNotExist()

        // Shown while typing a medication name
        composeTestRule.onNodeWithTag("medication_input").performTextInput("Vitamina D")
        composeTestRule.onNodeWithTag("manage_stock_button").assertIsDisplayed()

        // Remains shown after adding the medication (even with blank input)
        composeTestRule.onNodeWithTag("add_medication_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("manage_stock_button").assertIsDisplayed()
    }
}
