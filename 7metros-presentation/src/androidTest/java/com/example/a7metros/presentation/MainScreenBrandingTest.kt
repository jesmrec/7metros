package com.example.a7metros.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.a7metros.presentation.theme._7metrosTheme
import org.junit.Rule
import org.junit.Test

class MainScreenBrandingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun drawerHeader_showsLogoAndAppName() {
        composeTestRule.setContent {
            _7metrosTheme {
                MainScreenDrawerContent()
            }
        }

        composeTestRule.onNodeWithTag("app_logo").assertIsDisplayed()
        composeTestRule.onNodeWithText("7metros").assertIsDisplayed()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun topBarAndDrawerHeader_showIdenticalAppName() {
        composeTestRule.setContent {
            _7metrosTheme {
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                Column {
                    MainScreenTopBar(drawerState = drawerState, scope = scope)
                    MainScreenDrawerContent()
                }
            }
        }

        composeTestRule.onAllNodesWithText("7metros").assertCountEquals(2)
    }
}
