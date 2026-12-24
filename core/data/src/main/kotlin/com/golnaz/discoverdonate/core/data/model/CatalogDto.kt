package com.golnaz.discoverdonate.core.data.model

data class CatalogDto(
    val highlightedCampaigns: HighlightedCampaignsDto,
    val categories: List<CategoryDto>,
    val campaigns: List<CampaignDto>,
)
data class CategoryDto(val id: String, val title: String)
data class CampaignDto(
    val id: String, val title: String, val description: String,
    val imageUrl: String, val categoryId: String,
    val raisedAmount: Int, val goalAmount: Int, val isActive: Boolean,
)
data class HighlightedCampaignsDto(val urgent: String?, val spotlight: String?)