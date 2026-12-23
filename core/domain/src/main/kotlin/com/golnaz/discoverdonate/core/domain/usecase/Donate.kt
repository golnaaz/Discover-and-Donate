package com.golnaz.discoverdonate.core.domain.usecase

import com.golnaz.discoverdonate.core.domain.repository.CampaignRepository
import javax.inject.Inject

class Donate @Inject constructor(private val repository: CampaignRepository) {

    suspend operator fun invoke(
        campaignId: String,
        amount: Int,
        idempotencyKey: String,
    ) {
        require(amount > 0) { "Donation amount must be positive" }
        repository.donate(campaignId, amount, idempotencyKey)
    }
}