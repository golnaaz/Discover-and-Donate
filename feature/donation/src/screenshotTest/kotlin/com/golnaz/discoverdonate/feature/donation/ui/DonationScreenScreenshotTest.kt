package com.golnaz.discoverdonate.feature.donation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.golnaz.discoverdonate.core.designsystem.theme.DiscoverDonateTheme
import kotlinx.collections.immutable.persistentListOf

@PreviewTest
@Preview(showBackground = true)
@Composable
private fun DonationLoadingPreview() {
    DiscoverDonateTheme {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

@PreviewTest
@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun DonationLoadedDefaultAmountPreview() {
    DiscoverDonateTheme {
        DonationContent(
            state = screenshotLoadedState(selectedAmount = 10),
            onAmountSelected = {},
            onDonate = {},
        )
    }
}

@PreviewTest
@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun DonationLoadedDifferentAmountPreview() {
    DiscoverDonateTheme {
        DonationContent(
            state = screenshotLoadedState(selectedAmount = 20),
            onAmountSelected = {},
            onDonate = {},
        )
    }
}

@PreviewTest
@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun DonationLoadingDonatePreview() {
    DiscoverDonateTheme {
        DonationContent(
            state = screenshotLoadedState(isLoading = true),
            onAmountSelected = {},
            onDonate = {},
        )
    }
}

private fun screenshotLoadedState(
    selectedAmount: Int = 10,
    isLoading: Boolean = false,
) = DonationUiState.Loaded(
    campaign = CampaignUiState(
        id = "campaign_1",
        title = "Meals for Families",
        description = "Help families buy food at local markets while they recover from flooding.",
        imageUrl = "img_campaign_families",
        raisedAmount = 650,
        goalAmount = 1000,
        progress = 0.65f,
        progressPercent = 65,
    ),
    amounts = persistentListOf(5, 10, 20),
    selectedAmount = selectedAmount,
    isLoading = isLoading,
)