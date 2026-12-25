package com.golnaz.discoverdonate.feature.donation.ui

sealed interface DonationEvent {
    data object OnBack : DonationEvent
    data class OnSuccess(val donatedAmount: Int) : DonationEvent
    data class OnError(val message: String) : DonationEvent
}