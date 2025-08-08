package com.example.cats.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import com.example.cats.ui.components.AppScaffold
import com.example.cats.ui.theme.CatsTheme
import org.junit.Rule
import org.junit.Test

class AppScaffoldUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun bottomBar_showsTabsAndLabels() {
        composeTestRule.setContent {
            CatsTheme {
                val navController = rememberNavController()
                AppScaffold(
                    navController = navController,
                    title = "Cats",
                    showBottomBar = true
                ) { }
            }
        }

        composeTestRule.onNodeWithText("Cats").assertIsDisplayed()
        composeTestRule.onNodeWithText("All").assertIsDisplayed()
        composeTestRule.onNodeWithText("Favourites").assertIsDisplayed()
    }
}


