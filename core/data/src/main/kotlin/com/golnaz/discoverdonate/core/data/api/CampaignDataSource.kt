package com.golnaz.discoverdonate.core.data.api

import com.golnaz.discoverdonate.core.data.model.CatalogDto

interface CampaignDataSource {
    suspend fun fetchCatalog(): CatalogDto
    suspend fun donate(campaignId: String, amountMeals: Int)
}