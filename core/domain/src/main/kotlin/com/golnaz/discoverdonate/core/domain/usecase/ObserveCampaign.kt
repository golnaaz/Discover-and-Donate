package com.golnaz.discoverdonate.core.domain.usecase

import com.golnaz.discoverdonate.core.domain.repository.CampaignRepository
import javax.inject.Inject

class ObserveCampaign @Inject constructor(private val repository: CampaignRepository) {

    operator fun invoke(id: String) = repository.observeCampaign(id)
}