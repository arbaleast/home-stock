package com.homestock.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import com.homestock.MainActivity
import org.junit.Rule
import org.junit.Test

/**
 * End-to-end Compose UI test — runs on device/emulator.
 */
class MainActivityNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun app_startsAndRendersContent() {
        // Wait for app to render (startup + sync)
        Thread.sleep(10000)

        // Verify Compose content exists - use onRoot to find any compose UI
        composeTestRule.onRoot().assertExists()
    }
}