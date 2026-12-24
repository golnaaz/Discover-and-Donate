package com.golnaz.discoverdonate.core.data.mapper

import com.golnaz.discoverdonate.core.data.model.CampaignDto
import com.golnaz.discoverdonate.core.data.model.CatalogDto
import com.golnaz.discoverdonate.core.domain.model.Campaign
import com.golnaz.discoverdonate.core.domain.model.Catalog
import com.golnaz.discoverdonate.core.domain.model.Category

fun CatalogDto.toDomain() = Catalog(
    categories = categories.map { Category(it.id, it.title) },
    campaigns = campaigns.map { it.toDomain() },
    urgentId = highlightedCampaigns.urgent,
    spotlightId = highlightedCampaigns.spotlight,
)

fun CampaignDto.toDomain() = Campaign(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    categoryId = categoryId,
    raisedAmount = raisedAmount,
    goalAmount = goalAmount,
    isActive = isActive
)