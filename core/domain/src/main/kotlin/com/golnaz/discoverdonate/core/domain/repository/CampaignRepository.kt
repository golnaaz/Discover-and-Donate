package com.golnaz.discoverdonate.core.domain.repository

import com.golnaz.discoverdonate.core.domain.model.Campaign
import com.golnaz.discoverdonate.core.domain.model.Catalog
import kotlinx.coroutines.flow.Flow

interface CampaignRepository {
    fun observeCatalog(): Flow<Catalog>

    fun observeCampaign(id: String): Flow<Campaign?>

    suspend fun refresh()

    suspend fun donate(campaignId: String, amount: Int, idempotencyKey: String)
}