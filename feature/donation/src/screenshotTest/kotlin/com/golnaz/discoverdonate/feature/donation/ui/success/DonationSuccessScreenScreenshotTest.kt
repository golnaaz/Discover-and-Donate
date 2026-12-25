package com.golnaz.discoverdonate.feature.donation.ui.success

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.golnaz.discoverdonate.core.designsystem.theme.DiscoverDonateTheme

@PreviewTest
@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun DonationSuccessPreview() {
    DiscoverDonateTheme {
        DonationSuccessContent(
            state = DonationSuccessUiState(
                campaignTitle = "Meals for Families",
                donatedAmount = 10,
                raisedAmount = 660,
                goalAmount = 1000,
                progress = 0.66f,
                progressPercent = 66,
            ),
            onBack = {},
        )
    }
}

@PreviewTest
@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun DonationSuccessHighAmountPreview() {
    DiscoverDonateTheme {
        DonationSuccessContent(
            state = DonationSuccessUiState(
                campaignTitle = "Breakfast at School",
                donatedAmount = 20,
                raisedAmount = 820,
                goalAmount = 1000,
                progress = 0.82f,
                progressPercent = 82,
            ),
            onBack = {},
        )
    }
}