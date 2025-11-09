package com.example.zoroastervers.ui.donation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.NavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock

@RunWith(AndroidJUnit4::class)
class DonationScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun donationScreen_elementsAreDisplayed() {
        val mockNavController = mock<NavController>()

        composeTestRule.setContent {
            DonationScreen(navController = mockNavController)
        }

        // Verify top bar title
        composeTestRule.onNodeWithText("Support the Author").assertIsDisplayed()

        // Verify hero section text
        composeTestRule.onNodeWithText("Join Me in Building the Zoroastervers").assertIsDisplayed()
        composeTestRule.onNodeWithText("Your support fuels new stories, characters, and adventures.").assertIsDisplayed()

        // Verify intro copy
        composeTestRule.onNodeWithText("I’m creating a living universe — a 20‑volume saga with ebooks, podcasts, and audiobooks crafted by me. This app is the heart of that journey, and you’re invited to walk it with me.").assertIsDisplayed()

        // Verify tier section title and a tier card element
        composeTestRule.onNodeWithText("Choose your impact").assertIsDisplayed()
        composeTestRule.onNodeWithText("Fuel My Writing — $3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Most Popular").assertIsDisplayed()

        // Verify progress section
        composeTestRule.onNodeWithText("Current goal").assertIsDisplayed()
        composeTestRule.onNodeWithText("Fund cover art for Volume 1 — 72% complete").assertIsDisplayed()

        // Verify supporters wall
        composeTestRule.onNodeWithText("Supporters’ wall").assertIsDisplayed()
        composeTestRule.onNodeWithText("AR").assertIsDisplayed()

        // Verify closing note
        composeTestRule.onNodeWithText("Thank you for believing in this dream. With your help, the Zoroastervers won’t just be my story — it will be ours.").assertIsDisplayed()
    }
}
