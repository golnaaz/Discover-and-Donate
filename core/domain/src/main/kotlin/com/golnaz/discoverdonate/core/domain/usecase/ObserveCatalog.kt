package com.golnaz.discoverdonate.core.domain.usecase

import com.golnaz.discoverdonate.core.domain.repository.CampaignRepository
import javax.inject.Inject

class ObserveCatalog @Inject constructor(private val repository: CampaignRepository) {

    operator fun invoke() = repository.observeCatalog()
}