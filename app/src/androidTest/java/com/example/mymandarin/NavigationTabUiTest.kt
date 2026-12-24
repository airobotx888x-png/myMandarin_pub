package com.example.mymandarin

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasRole
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.mutableStateOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NavigationTabUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun allFiveMainTabsAreDisplayedAndTranslateStartsSelected() {
        composeRule.setContent {
            TabBar(current = MainTab.TRANSLATE, onSelect = {})
        }

        listOf("Translate", "Category", "Favorites", "History", "Menu").forEach { label ->
            composeRule.onNodeWithText(label).assertExists()
        }
        composeRule.onNodeWithText("Translate").assertIsSelected()
    }

    @Test
    fun selectingEachTabCallsTheMatchingDestinationAndUpdatesSelection() {
        val selected = mutableStateOf(MainTab.TRANSLATE)
        composeRule.setContent {
            TabBar(current = selected.value, onSelect = { selected.value = it })
        }

        val cases = listOf(
            "Category" to MainTab.CATEGORY,
            "Favorites" to MainTab.FAVS,
            "History" to MainTab.HISTORY,
            "Menu" to MainTab.MENU,
            "Translate" to MainTab.TRANSLATE
        )
        cases.forEach { (label, destination) ->
            composeRule.onNodeWithText(label).performClick()
            composeRule.runOnIdle { assertEquals(destination, selected.value) }
            composeRule.onNodeWithText(label).assertIsSelected()
        }
    }

    @Test
    fun exactlyFiveTabRoleNodesAreExposedToAccessibilityServices() {
        composeRule.setContent {
            TabBar(current = MainTab.TRANSLATE, onSelect = {})
        }
        composeRule.onAllNodes(hasRole(Role.Tab)).assertCountEquals(5)
    }
}
