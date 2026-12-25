package com.golnaz.discoverdonate.feature.donation.ui.success

internal data class DonationSuccessUiState(
    val campaignTitle: String,
    val donatedAmount: Int,
    val raisedAmount: Int,
    val goalAmount: Int,
    val progress: Float,
    val progressPercent: Int,
)