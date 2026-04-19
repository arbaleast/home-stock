package com.homestock.ui

import dagger.hilt.android.testing.HiltAndroidRule
import org.junit.Before
import org.junit.Rule

/**
 * Base class for Compose UI tests with Hilt injection.
 * Usage:
 *   @RunWith(AndroidJUnit4::class)
 *   @HiltAndroidTest
 *   class MyScreenTest : BaseComposeTest() {
 *       @Inject override val hiltRule get() = hiltAndroidRule
 *       // ...
 *   }
 */
abstract class BaseComposeTest {
    open val hiltRule: HiltAndroidRule by lazy { HiltAndroidRule(this) }

    @get:Rule
    val composeTestRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Before
    open fun setup() {
        hiltRule.inject()
    }
}
