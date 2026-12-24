package com.golnaz.discoverdonate.core.data.fake

import com.golnaz.discoverdonate.core.data.model.CampaignDto
import com.golnaz.discoverdonate.core.data.model.CatalogDto
import com.golnaz.discoverdonate.core.data.model.CategoryDto
import com.golnaz.discoverdonate.core.data.model.HighlightedCampaignsDto

internal val initialCatalog = CatalogDto(
    highlightedCampaigns = HighlightedCampaignsDto(
        urgent = "campaign_1",
        spotlight = "campaign_2",
    ),
    categories = listOf(
        CategoryDto("emergency", "Emergency Response"),
        CategoryDto("education", "School Meals"),
        CategoryDto("community", "Community Support"),
    ),
    campaigns = listOf(
        CampaignDto(
            "campaign_1", "Meals for Families",
            "Help families affected by flooding.",
            "https://example.com/families.jpg",
            "emergency", raisedAmount = 650, goalAmount = 1000, isActive = true
        ),
        CampaignDto(
            id = "campaign_2",
            title = "Breakfast at School",
            description = "Provide nutritious meals to children.",
            imageUrl = "https://example.com/school.jpg",
            raisedAmount = 400,
            goalAmount = 1000,
            isActive = true,
            categoryId = "education"
        ),
        CampaignDto(
            "campaign_3", "Local Food Baskets",
            "Support local communities with food baskets.",
            "https://example.com/community.jpg",
            "community", raisedAmount = 800, goalAmount = 1000, isActive = false
        ),
    ),
)