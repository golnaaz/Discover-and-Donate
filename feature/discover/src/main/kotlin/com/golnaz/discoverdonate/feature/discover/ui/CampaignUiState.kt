package com.golnaz.discoverdonate.feature.discover.ui

import com.golnaz.discoverdonate.core.domain.model.Campaign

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