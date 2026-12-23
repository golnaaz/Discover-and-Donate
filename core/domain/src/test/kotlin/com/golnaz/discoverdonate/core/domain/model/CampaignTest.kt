package com.golnaz.discoverdonate.core.domain.model

import junit.framework.TestCase.assertEquals
import org.junit.Test

class CampaignTest {

    @Test
    fun `calculates progress`() {
        val campaign = campaign(raised = 650, goal = 1000)
        assertEquals(0.65f, campaign.progress, 0.001f)
        assertEquals(65, campaign.progressPercent)
    }

    @Test
    fun `caps progress when the goal is exceeded`() {
        val campaign = campaign(raised = 1200, goal = 1000)
        assertEquals(1f, campaign.progress, 0.001f)
        assertEquals(100, campaign.progressPercent)
    }

    @Test
    fun `rounds the percentage down`() {
        assertEquals(99, campaign(raised = 999, goal = 1000).progressPercent)
    }

    @Test
    fun `progress is zero when the goal is zero`() {
        val campaign = campaign(raised = 50, goal = 0)
        assertEquals(0f, campaign.progress, 0.001f)
        assertEquals(0, campaign.progressPercent)
    }

    private fun campaign(raised: Int, goal: Int) = Campaign(
        id = "campaign_1",
        title = "Meals for Families",
        description = "",
        imageUrl = "",
        categoryId = "emergency",
        raisedAmount = raised,
        goalAmount = goal,
        isActive = true,
    )
}