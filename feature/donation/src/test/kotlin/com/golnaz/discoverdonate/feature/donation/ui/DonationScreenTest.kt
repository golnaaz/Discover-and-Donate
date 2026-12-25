package com.golnaz.discoverdonate.feature.donation.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.golnaz.discoverdonate.core.designsystem.theme.DiscoverDonateTheme
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class DonationScreenTest {

    @get:Rule val composeRule = createComposeRule()

    @Test
    fun `campaign title is displayed`() {
        showDonationContent(state = loadedState())

        composeRule.onNodeWithText("Meals for Families").assertExists()
    }

    @Test
    fun `all amount chips are displayed`() {
        showDonationContent(state = loadedState())

        composeRule.onNodeWithText("€5").assertExists()
        composeRule.onNodeWithText("€10").assertExists()
        composeRule.onNodeWithText("€20").assertExists()
    }

    @Test
    fun `donate button shows selected amount`() {
        showDonationContent(state = loadedState(selectedAmount = 10))

        composeRule.onNodeWithText("Donate €10").assertExists()
    }

    @Test
    fun `clicking an amount chip invokes onAmountSelected with that amount`() {
        var selectedAmount: Int? = null

        showDonationContent(state = loadedState(), onAmountSelected = { selectedAmount = it })

        composeRule.onNodeWithText("€20").performScrollTo().performClick()

        assertEquals(20, selectedAmount)
    }

    @Test
    fun `clicking donate button invokes onDonate`() {
        var donateClicked = false

        showDonationContent(state = loadedState(), onDonate = { donateClicked = true })

        composeRule.onNodeWithText("Donate €10").performClick()

        assertTrue(donateClicked)
    }

    private fun showDonationContent(
        state: DonationUiState.Loaded,
        onAmountSelected: (Int) -> Unit = {},
        onDonate: () -> Unit = {},
    ) {
        composeRule.setContent {
            DiscoverDonateTheme {
                DonationContent(
                    state = state,
                    onAmountSelected = onAmountSelected,
                    onDonate = onDonate,
                )
            }
        }
        composeRule.waitForIdle()
    }
}

private val fakeCampaign = CampaignUiState(
    id = "campaign_1",
    title = "Meals for Families",
    description = "Help families affected by flooding.",
    imageUrl = "img_campaign_families",
    raisedAmount = 650,
    goalAmount = 1000,
    progress = 0.65f,
    progressPercent = 65,
)

private fun loadedState(selectedAmount: Int = 10) = DonationUiState.Loaded(
    campaign = fakeCampaign,
    amounts = persistentListOf(5, 10, 20),
    selectedAmount = selectedAmount,
    isLoading = false,
)