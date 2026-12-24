package com.golnaz.discoverdonate.core.data.api

import com.golnaz.discoverdonate.core.data.fake.FakeApiConfig
import com.golnaz.discoverdonate.core.data.fake.FakeApiException
import com.golnaz.discoverdonate.core.data.fake.FakeApiMode
import com.golnaz.discoverdonate.core.data.fake.initialCatalog
import com.golnaz.discoverdonate.core.data.model.CatalogDto
import kotlinx.coroutines.delay
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class CampaignDataSourceImpl @Inject constructor(): CampaignDataSource {
    override suspend fun fetchCatalog(): CatalogDto {
        delay(FakeApiConfig.catalogDelay.milliseconds)
        maybeThrow("catalog fetch")
        return initialCatalog
    }

    override suspend fun donate(campaignId: String, amountMeals: Int) {
        delay(FakeApiConfig.donationDelay.milliseconds)
        maybeThrow("donation")
    }

    private fun maybeThrow(operation: String) {
       when(FakeApiConfig.mode) {
           FakeApiMode.SUCCESS -> Unit
           FakeApiMode.ALWAYS_FAIL -> throw FakeApiException("Simulated $operation failure")
           FakeApiMode.FLAKY -> {
               if (Math.random() < FakeApiConfig.failureRate)
                   throw FakeApiException("Flaky $operation failure")
           }
       }
    }
}