package com.golnaz.discoverdonate.feature.donation.ui.success

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.golnaz.discoverdonate.core.designsystem.theme.DiscoverDonateTheme
import junit.framework.TestCase.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class DonationSuccessScreenTest {

    @get:Rule val composeRule = createComposeRule()

    @Test
    fun `thank you heading is displayed`() {
        showSuccessContent(state = fakeState())

        composeRule.onNodeWithText("Thank you!").assertExists()
    }

    @Test
    fun `donated amount appears in message`() {
        showSuccessContent(state = fakeState(donatedAmount = 10))

        composeRule.onNodeWithText("Your €10 donation supports", substring = true).assertExists()
    }

    @Test
    fun `campaign title appears in message`() {
        showSuccessContent(state = fakeState(campaignTitle = "Meals for Families"))

        composeRule.onNodeWithText("Meals for Families", substring = true).assertExists()
    }

    @Test
    fun `raised amount and goal are displayed`() {
        showSuccessContent(state = fakeState(raisedAmount = 660, goalAmount = 1000))

        composeRule.onNodeWithText("€660 of €1000", substring = true).assertExists()
    }

    @Test
    fun `progress percent is displayed`() {
        showSuccessContent(state = fakeState(progressPercent = 66))

        composeRule.onNodeWithText("66%").assertExists()
    }

    @Test
    fun `clicking back button invokes onBack`() {
        var backClicked = false

        showSuccessContent(state = fakeState(), onBack = { backClicked = true })

        composeRule.onNodeWithText("Back to campaigns").performClick()

        assertTrue(backClicked)
    }

    private fun showSuccessContent(
        state: DonationSuccessUiState,
        onBack: () -> Unit = {},
    ) {
        composeRule.setContent {
            DiscoverDonateTheme {
                DonationSuccessContent(state = state, onBack = onBack)
            }
        }
        composeRule.waitForIdle()
    }
}

private fun fakeState(
    campaignTitle: String = "Meals for Families",
    donatedAmount: Int = 10,
    raisedAmount: Int = 660,
    goalAmount: Int = 1000,
    progress: Float = 0.66f,
    progressPercent: Int = 66,
) = DonationSuccessUiState(
    campaignTitle = campaignTitle,
    donatedAmount = donatedAmount,
    raisedAmount = raisedAmount,
    goalAmount = goalAmount,
    progress = progress,
    progressPercent = progressPercent,
)