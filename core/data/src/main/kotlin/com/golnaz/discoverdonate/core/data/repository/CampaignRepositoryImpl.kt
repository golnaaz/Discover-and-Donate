package com.golnaz.discoverdonate.core.data.repository

import com.golnaz.discoverdonate.core.data.api.CampaignDataSource
import com.golnaz.discoverdonate.core.data.mapper.toDomain
import com.golnaz.discoverdonate.core.domain.model.Campaign
import com.golnaz.discoverdonate.core.domain.model.Catalog
import com.golnaz.discoverdonate.core.domain.repository.CampaignRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CampaignRepositoryImpl @Inject constructor(
    private val remote: CampaignDataSource
) : CampaignRepository {
    private val catalogState = MutableStateFlow<Catalog?>(null)
    private val processedKeys = mutableSetOf<String>()

    override fun observeCatalog(): Flow<Catalog> {
        return catalogState.filterNotNull()
    }

    override fun observeCampaign(id: String): Flow<Campaign?> {
        return catalogState.map { it?.campaigns?.find { campaign -> campaign.id == id } }
    }

    override suspend fun refresh() {
        val catalog = remote.fetchCatalog()
        catalogState.value = catalog.toDomain()
    }

    override suspend fun donate(
        campaignId: String,
        amount: Int,
        idempotencyKey: String
    ) {
        if (idempotencyKey in processedKeys) return
        remote.donate(campaignId = campaignId, amountMeals = amount)
        catalogState.update { current ->
            current?.copy(
                campaigns = current.campaigns.map { campaign ->
                    if (campaign.id == campaignId) {
                        campaign.copy(raisedAmount = campaign.raisedAmount + amount)
                    } else campaign
                }
            )
        }
        processedKeys.add(idempotencyKey)
    }
}