package com.golnaz.discoverdonate.feature.discover.ui

import app.cash.turbine.test
import com.golnaz.discoverdonate.core.domain.model.Campaign
import com.golnaz.discoverdonate.core.domain.model.Catalog
import com.golnaz.discoverdonate.core.domain.model.Category
import com.golnaz.discoverdonate.core.domain.usecase.ObserveCatalog
import com.golnaz.discoverdonate.core.domain.usecase.RefreshCatalog
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val observeCatalog: ObserveCatalog = mockk()
    private val refreshCatalog: RefreshCatalog = mockk()

    private fun viewModel() = DiscoverViewModel(refreshCatalog, observeCatalog)

    @Test
    fun `initial state is Loading`() = runTest(mainDispatcherRule.testDispatcher) {
        every { observeCatalog() } returns emptyFlow()
        coEvery { refreshCatalog() } just runs

        viewModel().state.test {
            assertEquals(DiscoverUiState.Loading, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when catalog emits, state transitions to Loaded with correct data`() = runTest(mainDispatcherRule.testDispatcher) {
        every { observeCatalog() } returns flowOf(fakeCatalog)
        coEvery { refreshCatalog() } just runs

        viewModel().state.test {
            skipItems(1) // Loading
            val loaded = awaitItem() as DiscoverUiState.Loaded
            assertEquals("Meals for Families", loaded.highlighted?.title)
            assertTrue(loaded.isUrgent)
            assertEquals(1, loaded.sections.size)
            assertEquals("School Meals", loaded.sections[0].category.title)
            assertEquals(1, loaded.sections[0].campaigns.size)
            assertEquals("Breakfast at School", loaded.sections[0].campaigns[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when urgentId is null, spotlight campaign becomes highlighted`() = runTest(mainDispatcherRule.testDispatcher) {
        every { observeCatalog() } returns flowOf(fakeCatalog.copy(urgentId = null))
        coEvery { refreshCatalog() } just runs

        viewModel().state.test {
            skipItems(1)
            val loaded = awaitItem() as DiscoverUiState.Loaded
            assertEquals("Breakfast at School", loaded.highlighted?.title)
            assertTrue(!loaded.isUrgent)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when both urgentId and spotlightId are null, highlighted is null`() = runTest(mainDispatcherRule.testDispatcher) {
        every { observeCatalog() } returns flowOf(fakeCatalog.copy(urgentId = null, spotlightId = null))
        coEvery { refreshCatalog() } just runs

        viewModel().state.test {
            skipItems(1)
            val loaded = awaitItem() as DiscoverUiState.Loaded
            assertEquals(null, loaded.highlighted)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `inactive campaigns are excluded from sections`() = runTest(mainDispatcherRule.testDispatcher) {
        every { observeCatalog() } returns flowOf(
            fakeCatalog.copy(
                campaigns = fakeCatalog.campaigns + Campaign(
                    id = "campaign_3",
                    title = "Inactive Campaign",
                    description = "",
                    imageUrl = "",
                    categoryId = "education",
                    raisedAmount = 0,
                    goalAmount = 100,
                    isActive = false,
                )
            )
        )
        coEvery { refreshCatalog() } just runs

        viewModel().state.test {
            skipItems(1)
            val loaded = awaitItem() as DiscoverUiState.Loaded
            assertEquals(1, loaded.sections[0].campaigns.size)
            assertEquals("Breakfast at School", loaded.sections[0].campaigns[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `inactive urgent campaign falls back to spotlight`() = runTest(mainDispatcherRule.testDispatcher) {
        every { observeCatalog() } returns flowOf(
            fakeCatalog.copy(
                campaigns = fakeCatalog.campaigns.map {
                    if (it.id == "campaign_1") it.copy(isActive = false) else it
                }
            )
        )
        coEvery { refreshCatalog() } just runs

        viewModel().state.test {
            skipItems(1)
            val loaded = awaitItem() as DiscoverUiState.Loaded
            assertEquals("Breakfast at School", loaded.highlighted?.title)
            assertTrue(!loaded.isUrgent)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `category with no active campaigns is hidden`() = runTest(mainDispatcherRule.testDispatcher) {
        every { observeCatalog() } returns flowOf(
            fakeCatalog.copy(
                categories = listOf(
                    Category("education", "School Meals"),
                    Category("community", "Community"),
                ),
                campaigns = fakeCatalog.campaigns + Campaign(
                    id = "campaign_3",
                    title = "Inactive Community",
                    description = "",
                    imageUrl = "",
                    categoryId = "community",
                    raisedAmount = 0,
                    goalAmount = 100,
                    isActive = false,
                )
            )
        )
        coEvery { refreshCatalog() } just runs

        viewModel().state.test {
            skipItems(1)
            val loaded = awaitItem() as DiscoverUiState.Loaded
            assertEquals(1, loaded.sections.size)
            assertEquals("School Meals", loaded.sections[0].category.title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `all campaigns inactive results in Empty state`() = runTest(mainDispatcherRule.testDispatcher) {
        every { observeCatalog() } returns flowOf(
            fakeCatalog.copy(
                campaigns = fakeCatalog.campaigns.map { it.copy(isActive = false) }
            )
        )
        coEvery { refreshCatalog() } just runs

        viewModel().state.test {
            skipItems(1)
            assertEquals(DiscoverUiState.Empty, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when refresh fails, error event is sent`() = runTest(mainDispatcherRule.testDispatcher) {
        every { observeCatalog() } returns emptyFlow()
        coEvery { refreshCatalog() } throws RuntimeException("Network error")

        val vm = viewModel()
        vm.event.test {
            val event = awaitItem() as DiscoverEvent.OnError
            assertEquals("Network error", event.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when retry is called, refresh is triggered again`() = runTest(mainDispatcherRule.testDispatcher) {
        every { observeCatalog() } returns emptyFlow()
        coEvery { refreshCatalog() } throws RuntimeException("fail")

        val vm = viewModel()
        vm.event.test {
            awaitItem() // first failure from init
            vm.retry()
            awaitItem() // second failure from retry
            cancelAndIgnoreRemainingEvents()
        }
        coVerify(exactly = 2) { refreshCatalog() }
    }

    companion object {
        private val fakeCatalog = Catalog(
            categories = listOf(Category("education", "School Meals")),
            campaigns = listOf(
                Campaign(
                    id = "campaign_1",
                    title = "Meals for Families",
                    description = "Help families affected by flooding.",
                    imageUrl = "img_campaign_families",
                    categoryId = "emergency",
                    raisedAmount = 650,
                    goalAmount = 1000,
                    isActive = true,
                ),
                Campaign(
                    id = "campaign_2",
                    title = "Breakfast at School",
                    description = "Nutritious meals for children.",
                    imageUrl = "img_campaign_school",
                    categoryId = "education",
                    raisedAmount = 400,
                    goalAmount = 1000,
                    isActive = true,
                ),
            ),
            urgentId = "campaign_1",
            spotlightId = "campaign_2",
        )
    }
}