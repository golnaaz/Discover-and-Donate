package com.golnaz.discoverdonate.feature.donation.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.golnaz.discoverdonate.core.domain.usecase.Donate
import com.golnaz.discoverdonate.core.domain.usecase.ObserveCampaign
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
internal class DonationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeCampaign: ObserveCampaign,
    private val donate: Donate,
) : ViewModel() {

    private val campaignId: String = checkNotNull(savedStateHandle["campaignId"])

    private val selectedAmount = MutableStateFlow(10)
    private val isLoading = MutableStateFlow(false)
    private var idempotencyKey = UUID.randomUUID().toString()

    private val _event = Channel<DonationEvent>()
    val event = _event.receiveAsFlow()

    val state = combine(observeCampaign(campaignId), selectedAmount, isLoading) { campaign, amount, loading ->
        if (campaign == null) return@combine DonationUiState.Loading
        DonationUiState.Loaded(
            campaign = campaign.toUiState(),
            amounts = persistentListOf(5, 10, 20),
            selectedAmount = amount,
            isLoading = loading,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DonationUiState.Loading)

    fun onAmountSelected(amount: Int) {
        selectedAmount.value = amount
        idempotencyKey = UUID.randomUUID().toString()
    }

    fun onDonate() {
        val key = idempotencyKey
        viewModelScope.launch {
            isLoading.value = true
            runCatching {
                donate(campaignId, selectedAmount.value, key)
            }.onSuccess {
                _event.send(DonationEvent.OnSuccess(selectedAmount.value))
            }.onFailure { e ->
                if (e is CancellationException) throw e
                _event.send(DonationEvent.OnError(e.message ?: "Donation failed"))
            }
            isLoading.value = false
        }
    }
}