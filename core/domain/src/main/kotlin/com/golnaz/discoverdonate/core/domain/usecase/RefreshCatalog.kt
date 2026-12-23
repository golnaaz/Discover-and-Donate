package com.golnaz.discoverdonate.core.domain.usecase

import com.golnaz.discoverdonate.core.domain.repository.CampaignRepository
import javax.inject.Inject

class RefreshCatalog @Inject constructor(private val repository: CampaignRepository) {

    suspend operator fun invoke() = repository.refresh()
}