package com.golnaz.discoverdonate.feature.donation.ui

import com.golnaz.discoverdonate.core.domain.model.Campaign
import kotlinx.collections.immutable.ImmutableList

sealed interface DonationUiState {
    data object Loading : DonationUiState
    data class Loaded(
        val campaign: CampaignUiState,
        val amounts: ImmutableList<Int>,
        val selectedAmount: Int,
        val isLoading: Boolean,
    ) : DonationUiState
}

data class CampaignUiState(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val raisedAmount: Int,
    val goalAmount: Int,
    val progress: Float,
    val progressPercent: Int,
)

internal fun Campaign.toUiState() = CampaignUiState(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    raisedAmount = raisedAmount,
    goalAmount = goalAmount,
    progress = progress,
    progressPercent = progressPercent,
)