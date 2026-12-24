package com.golnaz.discoverdonate.feature.discover.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.golnaz.discoverdonate.core.designsystem.theme.DiscoverDonateTheme
import com.golnaz.discoverdonate.core.domain.model.Category
import kotlinx.collections.immutable.persistentListOf

@PreviewTest
@Preview(showBackground = true)
@Composable
private fun DiscoverLoadingPreview() {
    DiscoverDonateTheme {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

@PreviewTest
@Preview(showBackground = true, heightDp = 900)
@Composable
private fun DiscoverLoadedUrgentPreview() {
    DiscoverDonateTheme {
        DiscoverContent(state = screenshotLoadedState(isUrgent = true), onCampaignClick = {})
    }
}

@PreviewTest
@Preview(showBackground = true, heightDp = 900)
@Composable
private fun DiscoverLoadedSpotlightPreview() {
    DiscoverDonateTheme {
        DiscoverContent(state = screenshotLoadedState(isUrgent = false), onCampaignClick = {})
    }
}

@PreviewTest
@Preview(showBackground = true, heightDp = 900)
@Composable
private fun DiscoverLoadedNoHighlightPreview() {
    DiscoverDonateTheme {
        DiscoverContent(state = screenshotLoadedState(highlighted = null), onCampaignClick = {})
    }
}

private fun screenshotLoadedState(
    isUrgent: Boolean = true,
    highlighted: CampaignUiState? = CampaignUiState(
        id = "campaign_1",
        title = "Meals for Families",
        description = "Help families affected by flooding.",
        imageUrl = "img_campaign_families",
        raisedAmount = 650,
        goalAmount = 1000,
        progress = 0.65f,
        progressPercent = 65,
    ),
) = DiscoverUiState.Loaded(
    highlighted = highlighted,
    isUrgent = isUrgent,
    sections = persistentListOf(
        DiscoverUiState.Loaded.Section(
            category = Category("education", "School Meals"),
            campaigns = persistentListOf(
                CampaignUiState(
                    id = "campaign_2",
                    title = "Breakfast at School",
                    description = "Nutritious meals for children.",
                    imageUrl = "img_campaign_school",
                    raisedAmount = 400,
                    goalAmount = 1000,
                    progress = 0.4f,
                    progressPercent = 40,
                ),
            ),
        ),
        DiscoverUiState.Loaded.Section(
            category = Category("community", "Community Support"),
            campaigns = persistentListOf(
                CampaignUiState(
                    id = "campaign_3",
                    title = "Local Food Baskets",
                    description = "Support local communities.",
                    imageUrl = "img_campaign_community",
                    raisedAmount = 800,
                    goalAmount = 1000,
                    progress = 0.8f,
                    progressPercent = 80,
                ),
            ),
        ),
    ),
)