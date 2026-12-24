package com.golnaz.discoverdonate.feature.discover.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.golnaz.discoverdonate.core.domain.model.Category
import com.golnaz.discoverdonate.core.designsystem.theme.DiscoverDonateTheme
import junit.framework.TestCase.assertEquals
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class DiscoverScreenTest {

    @get:Rule val composeRule = createComposeRule()

    @Test
    fun `when hero card is clicked, callback is invoked with campaign id`() {
        var clickedId: String? = null

        showDiscoverContent(state = loadedState(isUrgent = true)) { clickedId = it }

        composeRule.onNodeWithText("Meals for Families").performClick()

        assertEquals("campaign_1", clickedId)
    }

    @Test
    fun `when campaign row is clicked, callback is invoked with campaign id`() {
        var clickedId: String? = null

        showDiscoverContent(state = loadedState()) { clickedId = it }

        composeRule.onNodeWithText("Breakfast at School").performClick()

        assertEquals("campaign_2", clickedId)
    }

    private fun showDiscoverContent(
        state: DiscoverUiState.Loaded,
        onCampaignClick: (String) -> Unit = {},
    ) {
        composeRule.setContent {
            DiscoverDonateTheme {
                DiscoverContent(state = state, onCampaignClick = onCampaignClick)
            }
        }
        composeRule.waitForIdle()
    }
}

private val heroCampaign = CampaignUiState(
    id = "campaign_1",
    title = "Meals for Families",
    description = "Help families affected by flooding.",
    imageUrl = "img_campaign_families",
    raisedAmount = 650,
    goalAmount = 1000,
    progress = 0.65f,
    progressPercent = 65,
)

private val schoolCampaign = CampaignUiState(
    id = "campaign_2",
    title = "Breakfast at School",
    description = "Nutritious meals for children.",
    imageUrl = "img_campaign_school",
    raisedAmount = 400,
    goalAmount = 1000,
    progress = 0.4f,
    progressPercent = 40,
)

private fun loadedState(
    isUrgent: Boolean = true,
    highlighted: CampaignUiState? = heroCampaign,
) = DiscoverUiState.Loaded(
    highlighted = highlighted,
    isUrgent = isUrgent,
    sections = persistentListOf(
        DiscoverUiState.Loaded.Section(
            category = Category("education", "School Meals"),
            campaigns = persistentListOf(schoolCampaign),
        ),
    ),
)