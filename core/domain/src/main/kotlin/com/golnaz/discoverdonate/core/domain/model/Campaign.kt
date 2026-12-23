package com.golnaz.discoverdonate.core.domain.model

data class Campaign(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val categoryId: String,
    val raisedAmount: Int,
    val goalAmount: Int,
    val isActive: Boolean,
) {
    val progress: Float
        get() = if (goalAmount <= 0) 0f
        else (raisedAmount.toFloat() / goalAmount).coerceIn(0f, 1f)

    val progressPercent: Int
        get() = if (goalAmount <= 0) 0
        else (raisedAmount * 100L / goalAmount).coerceIn(0L, 100L).toInt()
}