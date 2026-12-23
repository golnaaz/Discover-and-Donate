package com.golnaz.discoverdonate.core.domain.model

data class Category(
    val id: String,
    val title: String,
)
data class Catalog(
    val categories: List<Category>,
    val campaigns: List<Campaign>,
    val urgentId: String?,
    val spotlightId: String?,
)