package com.golnaz.discoverdonate.feature.discover.ui

import com.golnaz.discoverdonate.core.domain.model.Category
import kotlinx.collections.immutable.ImmutableList

internal sealed interface DiscoverUiState {

    data class Loaded(
        val highlighted: CampaignUiState?,
        val isUrgent: Boolean,
        val sections: ImmutableList<Section>,
    ) : DiscoverUiState {
        data class Section(
            val category: Category,
            val campaigns: ImmutableList<CampaignUiState>,
        )
    }

    data object Loading : DiscoverUiState
    data object Empty : DiscoverUiState
}