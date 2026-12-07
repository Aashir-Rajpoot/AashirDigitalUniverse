package com.aashir.universe

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class LaunchTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun launchesAndNavigates() {
        rule.waitUntil(6000) { rule.onAllNodesWithText("Projects").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("AASHIR DIGITAL UNIVERSE").assertExists()
        rule.onAllNodesWithText("Projects")[0].performClick()
        rule.onNodeWithText("21 of 21 projects").assertExists()
        rule.onNode(hasSetTextAction()).performTextInput("quran")
        rule.onNodeWithText("1 of 21 projects").assertExists()
    }
}
