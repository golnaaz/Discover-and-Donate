package com.golnaz.discoverdonate.core.data.repository

import app.cash.turbine.test
import com.golnaz.discoverdonate.core.data.api.CampaignDataSource
import com.golnaz.discoverdonate.core.data.model.CampaignDto
import com.golnaz.discoverdonate.core.data.model.CatalogDto
import com.golnaz.discoverdonate.core.data.model.CategoryDto
import com.golnaz.discoverdonate.core.data.model.HighlightedCampaignsDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class CampaignRepositoryImplTest {

    private val remote: CampaignDataSource = mockk()
    private lateinit var repository: CampaignRepositoryImpl

    @Before
    fun setUp() {
        repository = CampaignRepositoryImpl(remote)
    }

    @Test
    fun `observeCatalog emits nothing before refresh`() = runTest {
        repository.observeCatalog().test {
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `observeCatalog emits catalog after refresh`() = runTest {
        coEvery { remote.fetchCatalog() } returns fakeCatalogDto

        repository.observeCatalog().test {
            repository.refresh()
            val catalog = awaitItem()
            assertEquals(1, catalog.categories.size)
            assertEquals("Food", catalog.categories[0].title)
            assertEquals(2, catalog.campaigns.size)
            assertEquals("campaign_1", catalog.urgentId)
            assertEquals("campaign_2", catalog.spotlightId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `observeCampaign returns null before refresh`() = runTest {
        repository.observeCampaign("campaign_1").test {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `observeCampaign returns correct campaign after refresh`() = runTest {
        coEvery { remote.fetchCatalog() } returns fakeCatalogDto

        repository.observeCampaign("campaign_1").test {
            skipItems(1) // null before refresh
            repository.refresh()
            val campaign = awaitItem()
            assertEquals("campaign_1", campaign?.id)
            assertEquals("Help families", campaign?.title)
            assertEquals(500, campaign?.raisedAmount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `donate calls remote and updates raisedAmount`() = runTest {
        coEvery { remote.fetchCatalog() } returns fakeCatalogDto
        coEvery { remote.donate(any(), any()) } just runs

        repository.refresh()

        repository.observeCampaign("campaign_1").test {
            val before = awaitItem()
            assertEquals(500, before?.raisedAmount)

            repository.donate("campaign_1", 100, "key_1")

            val after = awaitItem()
            assertEquals(600, after?.raisedAmount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `donate with same idempotency key twice calls remote only once`() = runTest {
        coEvery { remote.fetchCatalog() } returns fakeCatalogDto
        coEvery { remote.donate(any(), any()) } just runs

        repository.refresh()
        repository.donate("campaign_1", 100, "key_1")
        repository.donate("campaign_1", 100, "key_1")

        coVerify(exactly = 1) { remote.donate("campaign_1", 100) }
    }

    @Test
    fun `donate with different idempotency keys calls remote each time`() = runTest {
        coEvery { remote.fetchCatalog() } returns fakeCatalogDto
        coEvery { remote.donate(any(), any()) } just runs

        repository.refresh()
        repository.donate("campaign_1", 100, "key_1")
        repository.donate("campaign_1", 100, "key_2")

        coVerify(exactly = 2) { remote.donate("campaign_1", 100) }
    }

    @Test
    fun `donate does not update raisedAmount on duplicate idempotency key`() = runTest {
        coEvery { remote.fetchCatalog() } returns fakeCatalogDto
        coEvery { remote.donate(any(), any()) } just runs

        repository.refresh()

        repository.observeCampaign("campaign_1").test {
            skipItems(1) // initial value after refresh

            repository.donate("campaign_1", 100, "key_1")
            val afterFirst = awaitItem()
            assertEquals(600, afterFirst?.raisedAmount)

            repository.donate("campaign_1", 100, "key_1") // duplicate — no emission
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    companion object {
        private val fakeCatalogDto = CatalogDto(
            highlightedCampaigns = HighlightedCampaignsDto(urgent = "campaign_1", spotlight = "campaign_2"),
            categories = listOf(CategoryDto(id = "food", title = "Food")),
            campaigns = listOf(
                CampaignDto(
                    id = "campaign_1",
                    title = "Help families",
                    description = "Flooding relief.",
                    imageUrl = "img_1",
                    categoryId = "food",
                    raisedAmount = 500,
                    goalAmount = 1000,
                    isActive = true,
                ),
                CampaignDto(
                    id = "campaign_2",
                    title = "School breakfast",
                    description = "Nutritious meals.",
                    imageUrl = "img_2",
                    categoryId = "food",
                    raisedAmount = 200,
                    goalAmount = 1000,
                    isActive = true,
                ),
            ),
        )
    }
}