package com.golnaz.discoverdonate.feature.discover.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.golnaz.discoverdonate.core.designsystem.R as DesignSystemR
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.golnaz.discoverdonate.core.designsystem.component.ProgressBar
import com.golnaz.discoverdonate.core.designsystem.theme.DiscoverDonateTheme
import com.golnaz.discoverdonate.core.designsystem.theme.Spacing
import com.golnaz.discoverdonate.core.domain.model.Category
import kotlinx.collections.immutable.persistentListOf

@Composable
fun DiscoverScreen(onCampaignClick: (String) -> Unit) {
    val viewModel: DiscoverViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is DiscoverEvent.OnError -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = "Retry",
                        duration = SnackbarDuration.Indefinite,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.retry()
                    }
                }
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    action = {
                        data.visuals.actionLabel?.let { label ->
                            TextButton(onClick = { data.performAction() }) {
                                Text(label)
                            }
                        }
                    },
                ) { Text(data.visuals.message) }
            }
        },
    ) { padding ->
        when (val s = state) {
            DiscoverUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            DiscoverUiState.Empty -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { Text("No campaigns available") }

            is DiscoverUiState.Loaded -> DiscoverContent(
                state = s,
                onCampaignClick = onCampaignClick,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
internal fun DiscoverContent(
    state: DiscoverUiState.Loaded,
    onCampaignClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier, contentPadding = PaddingValues(bottom = Spacing.large)) {
        item {
            Text(
                text = "Discover",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(
                    horizontal = Spacing.medium,
                    vertical = Spacing.medium,
                ),
            )
        }

        state.highlighted?.let { campaign ->
            item {
                HeroCard(
                    campaign = campaign,
                    isUrgent = state.isUrgent,
                    onClick = { onCampaignClick(campaign.id) },
                    modifier = Modifier.padding(horizontal = Spacing.medium),
                )
            }
            item {
                HorizontalDivider(
                    modifier = Modifier.padding(
                        horizontal = Spacing.medium,
                        vertical = Spacing.medium,
                    ),
                )
            }
        }

        state.sections.forEach { section ->
            item {
                Text(
                    text = section.category.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(
                        horizontal = Spacing.medium,
                        vertical = Spacing.xsmall,
                    ),
                )
            }
            items(section.campaigns) { campaign ->
                CampaignRow(
                    campaign = campaign,
                    onClick = { onCampaignClick(campaign.id) },
                    modifier = Modifier.padding(
                        horizontal = Spacing.medium,
                        vertical = Spacing.small,
                    ),
                )
            }
        }
    }
}

@Composable
private fun HeroCard(
    campaign: CampaignUiState,
    isUrgent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.clickable(
            indication = null,
            interactionSource = remember { MutableInteractionSource() },
            onClick = onClick,
        ),
    ) {
        Box {
            CampaignImage(
                imageUrl = campaign.imageUrl,
                contentDescription = campaign.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            UrgencyBadge(
                isUrgent = isUrgent,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(Spacing.small),
            )
        }
        Text(
            text = campaign.title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = Spacing.small),
        )
        ProgressBar(
            progress = campaign.progress,
            modifier = Modifier.padding(top = Spacing.small),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.xsmall),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "€${campaign.raisedAmount} of €${campaign.goalAmount}",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = "${campaign.progressPercent}%",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Composable
private fun UrgencyBadge(isUrgent: Boolean, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(25),
        color = Color.White,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(MaterialTheme.colorScheme.error, CircleShape),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isUrgent) "Urgent" else "Spotlight",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun CampaignRow(
    campaign: CampaignUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CampaignImage(
            imageUrl = campaign.imageUrl,
            contentDescription = campaign.title,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp)),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = campaign.title,
                style = MaterialTheme.typography.titleMedium,
            )
            ProgressBar(
                progress = campaign.progress,
                modifier = Modifier.padding(top = Spacing.xsmall),
            )
            Text(
                text = "${campaign.progressPercent}% funded",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = Spacing.xsmall),
            )
        }
    }
}

private fun resolveDrawable(imageUrl: String): Int = when (imageUrl) {
    "img_campaign_families" -> DesignSystemR.drawable.img_campaign_families
    "img_campaign_school" -> DesignSystemR.drawable.img_campaign_school
    "img_campaign_community" -> DesignSystemR.drawable.img_campaign_community
    else -> 0
}

@Composable
private fun CampaignImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val resId = resolveDrawable(imageUrl)
    if (resId != 0) {
        Image(
            painter = painterResource(resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant))
    }
}

@Preview(showBackground = true)
@Composable
private fun DiscoverContentPreview() {
    DiscoverDonateTheme {
        DiscoverContent(
            state = DiscoverUiState.Loaded(
                highlighted = CampaignUiState(
                    id = "1", title = "Meals for Families",
                    description = "Help families affected by flooding.",
                    imageUrl = "img_campaign_families",
                    raisedAmount = 650, goalAmount = 1000,
                    progress = 0.65f, progressPercent = 65,
                ),
                isUrgent = true,
                sections = persistentListOf(
                    DiscoverUiState.Loaded.Section(
                        category = Category("education", "School Meals"),
                        campaigns = persistentListOf(
                            CampaignUiState(
                                id = "2", title = "Breakfast at School",
                                description = "Nutritious meals for children.",
                                imageUrl = "img_campaign_school",
                                raisedAmount = 400, goalAmount = 1000,
                                progress = 0.4f, progressPercent = 40,
                            ),
                        ),
                    ),
                    DiscoverUiState.Loaded.Section(
                        category = Category("community", "Community Support"),
                        campaigns = persistentListOf(
                            CampaignUiState(
                                id = "3", title = "Local Food Baskets",
                                description = "Support local communities.",
                                imageUrl = "img_campaign_community",
                                raisedAmount = 800, goalAmount = 1000,
                                progress = 0.8f, progressPercent = 80,
                            ),
                        ),
                    ),
                ),
            ),
            onCampaignClick = {},
        )
    }
}