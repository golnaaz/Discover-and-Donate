package com.golnaz.discoverdonate.feature.donation.ui

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.golnaz.discoverdonate.core.domain.model.Campaign
import com.golnaz.discoverdonate.core.domain.usecase.Donate
import com.golnaz.discoverdonate.core.domain.usecase.ObserveCampaign
import io.mockk.coEvery
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotSame
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DonationViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val observeCampaign: ObserveCampaign = mockk()
    private val donate: Donate = mockk()

    private fun viewModel() = DonationViewModel(
        savedStateHandle = SavedStateHandle(mapOf("campaignId" to "campaign_1")),
        observeCampaign = observeCampaign,
        donate = donate,
    )

    @Test
    fun `initial state is Loading`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { observeCampaign("campaign_1") } returns flowOf(null)

        viewModel().state.test {
            assertEquals(DonationUiState.Loading, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when campaign emits, state transitions to Loaded`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { observeCampaign("campaign_1") } returns flowOf(null, fakeCampaign)

        viewModel().state.test {
            skipItems(1) // Loading
            val loaded = awaitItem() as DonationUiState.Loaded
            assertEquals("Meals for Families", loaded.campaign.title)
            assertEquals(10, loaded.selectedAmount)
            assertEquals(listOf(5, 10, 20), loaded.amounts.toList())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onAmountSelected updates selected amount in state`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { observeCampaign("campaign_1") } returns flowOf(fakeCampaign)

        val vm = viewModel()
        vm.state.test {
            skipItems(1) 
            val initial = awaitItem() as DonationUiState.Loaded
            assertEquals(10, initial.selectedAmount)

            vm.onAmountSelected(20)
            val updated = awaitItem() as DonationUiState.Loaded
            assertEquals(20, updated.selectedAmount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onDonate success sends OnSuccess event with donated amount`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { observeCampaign("campaign_1") } returns flowOf(fakeCampaign)
        coEvery { donate(any(), any(), any()) } just runs

        val vm = viewModel()
        vm.event.test {
            vm.onAmountSelected(5)
            vm.onDonate()
            val event = awaitItem() as DonationEvent.OnSuccess
            assertEquals(5, event.donatedAmount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onDonate failure sends OnError event`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { observeCampaign("campaign_1") } returns flowOf(fakeCampaign)
        coEvery { donate(any(), any(), any()) } throws RuntimeException("Payment failed")

        val vm = viewModel()
        vm.event.test {
            vm.onDonate()
            val event = awaitItem() as DonationEvent.OnError
            assertEquals("Payment failed", event.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `retry uses same idempotency key`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { observeCampaign("campaign_1") } returns flowOf(fakeCampaign)
        val capturedKeys = mutableListOf<String>()
        coEvery { donate(any(), any(), capture(capturedKeys)) } just runs

        val vm = viewModel()
        vm.onDonate()
        vm.onDonate()
        advanceUntilIdle()

        assertEquals(2, capturedKeys.size)
        assertEquals(capturedKeys[0], capturedKeys[1])
    }

    @Test
    fun `amount change generates new idempotency key`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { observeCampaign("campaign_1") } returns flowOf(fakeCampaign)
        val capturedKeys = mutableListOf<String>()
        coEvery { donate(any(), any(), capture(capturedKeys)) } just runs

        val vm = viewModel()
        vm.onDonate()
        vm.onAmountSelected(20)
        vm.onDonate()
        advanceUntilIdle()

        assertEquals(2, capturedKeys.size)
        assertNotSame(capturedKeys[0], capturedKeys[1])
    }

    companion object {
        private val fakeCampaign = Campaign(
            id = "campaign_1",
            title = "Meals for Families",
            description = "Help families affected by flooding.",
            imageUrl = "img_campaign_families",
            categoryId = "emergency",
            raisedAmount = 650,
            goalAmount = 1000,
            isActive = true,
        )
    }
}