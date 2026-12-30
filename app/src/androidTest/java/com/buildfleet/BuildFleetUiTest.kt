package com.buildfleet

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.buildfleet.presentation.onboarding.WelcomeScreen
import com.buildfleet.theme.BuildFleetTheme
import org.junit.Rule
import org.junit.Test

class BuildFleetUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun welcomeScreen_displaysBrandTaglineAndDemoActions() {
        composeRule.setContent {
            BuildFleetTheme {
                WelcomeScreen(
                    onGetStarted = {},
                    onLogin = {},
                    onCreateAccount = {},
                    onDemoCustomer = {},
                    onDemoOwner = {}
                )
            }
        }
        composeRule.onNodeWithText("BuildFleet").assertIsDisplayed()
        composeRule.onNodeWithText("Get Started").assertIsDisplayed()
        composeRule.onNodeWithText("Login").assertIsDisplayed()
        composeRule.onNodeWithText("Arjun Mehta").assertIsDisplayed()
        composeRule.onNodeWithText("Sree Balaji").assertIsDisplayed()
    }
}
