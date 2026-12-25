package com.golnaz.discoverdonate.feature.donation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.golnaz.discoverdonate.core.designsystem.component.PrimaryButton
import com.golnaz.discoverdonate.core.designsystem.component.ProgressBar
import com.golnaz.discoverdonate.core.designsystem.theme.DiscoverDonateTheme
import com.golnaz.discoverdonate.core.designsystem.theme.Spacing
import com.golnaz.discoverdonate.feature.donation.R
import kotlinx.collections.immutable.persistentListOf
import com.golnaz.discoverdonate.core.designsystem.R as DesignSystemR

@Composable
fun DonationScreen(campaignId: String, onBack: () -> Unit, onDonateSuccess: (Int) -> Unit) {
    val viewModel: DonationViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is DonationEvent.OnSuccess -> onDonateSuccess(event.donatedAmount)
                DonationEvent.OnBack -> onBack()
                is DonationEvent.OnError -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = { DonationTopBar(onBack = onBack) },
    ) { padding ->
        when (val s = state) {
            DonationUiState.Loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            is DonationUiState.Loaded -> DonationContent(
                state = s,
                onAmountSelected = viewModel::onAmountSelected,
                onDonate = viewModel::onDonate,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DonationTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = { Text("Campaign details") },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_back), contentDescription = "Back")
            }
        },
    )
}

@Composable
internal fun DonationContent(
    state: DonationUiState.Loaded,
    onAmountSelected: (Int) -> Unit,
    onDonate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            CampaignImage(
                imageUrl = state.campaign.imageUrl,
                contentDescription = state.campaign.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(horizontal = Spacing.medium)
                    .clip(RoundedCornerShape(12.dp)),
            )

            Column(modifier = Modifier.padding(Spacing.medium)) {
                Text(
                    text = state.campaign.title,
                    style = MaterialTheme.typography.headlineMedium,
                )

                Spacer(modifier = Modifier.height(Spacing.small))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "€${state.campaign.raisedAmount} of €${state.campaign.goalAmount}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${state.campaign.progressPercent}%",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.xsmall))

                ProgressBar(progress = state.campaign.progress)

                Spacer(modifier = Modifier.height(Spacing.large))

                Text(
                    text = "About this campaign",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(Spacing.small))
                Text(
                    text = state.campaign.description,
                    style = MaterialTheme.typography.bodyLarge,
                )

                Spacer(modifier = Modifier.height(Spacing.large))

                Text(
                    text = "Choose an amount",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(Spacing.small))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    state.amounts.forEach { amount ->
                        AmountChip(
                            amount = amount,
                            selected = amount == state.selectedAmount,
                            onClick = { onAmountSelected(amount) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        PrimaryButton(
            text = "Donate €${state.selectedAmount}",
            onClick = onDonate,
            enabled = !state.isLoading,
            modifier = Modifier.padding(Spacing.medium),
        )
    }
}

@Composable
private fun AmountChip(
    amount: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Text(
            text = "€$amount",
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
private fun CampaignImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val resId = when (imageUrl) {
        "img_campaign_families" -> DesignSystemR.drawable.img_campaign_families
        "img_campaign_school" -> DesignSystemR.drawable.img_campaign_school
        "img_campaign_community" -> DesignSystemR.drawable.img_campaign_community
        else -> 0
    }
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

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun DonationContentPreview() {
    DiscoverDonateTheme {
        DonationContent(
            state = DonationUiState.Loaded(
                campaign = CampaignUiState(
                    id = "1",
                    title = "Meals for Families",
                    description = "Help families buy food at local markets while they recover from flooding.",
                    imageUrl = "img_campaign_families",
                    raisedAmount = 650,
                    goalAmount = 1000,
                    progress = 0.65f,
                    progressPercent = 65,
                ),
                amounts = persistentListOf(5, 10, 20),
                selectedAmount = 10,
                isLoading = false,
            ),
            onAmountSelected = {},
            onDonate = {},
        )
    }
}