package com.golnaz.discoverdonate.feature.donation.ui.success

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.discoverdonate.core.domain.usecase.ObserveCampaign
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class DonationSuccessViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCampaign: ObserveCampaign,
) : ViewModel() {

    private val campaignId: String = checkNotNull(savedStateHandle["campaignId"])
    private val donatedAmount: Int = checkNotNull(savedStateHandle["donatedAmount"])

    val state = observeCampaign(campaignId)
        .filterNotNull()
        .map { campaign ->
            DonationSuccessUiState(
                campaignTitle = campaign.title,
                donatedAmount = donatedAmount,
                raisedAmount = campaign.raisedAmount,
                goalAmount = campaign.goalAmount,
                progress = campaign.progress,
                progressPercent = campaign.progressPercent,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}