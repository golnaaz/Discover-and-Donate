package com.golnaz.discoverdonate.feature.donation.ui.success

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.golnaz.discoverdonate.core.designsystem.component.PrimaryButton
import com.golnaz.discoverdonate.core.designsystem.component.ProgressBar
import com.golnaz.discoverdonate.core.designsystem.theme.DiscoverDonateTheme
import com.golnaz.discoverdonate.core.designsystem.theme.Spacing
import com.golnaz.discoverdonate.feature.donation.R

@Composable
fun DonationSuccessScreen(onBack: () -> Unit) {
    val viewModel: DonationSuccessViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold { padding ->
        val uiState = state
        if (uiState == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
        } else {
            DonationSuccessContent(
                state = uiState,
                onBack = onBack,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
internal fun DonationSuccessContent(
    state: DonationSuccessUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.medium),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color(0xFFD4EDE4), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = Color(0xFF2E7D52),
                    modifier = Modifier.size(48.dp),
                )
            }

            Spacer(modifier = Modifier.height(Spacing.large))

            Text(
                text = "Thank you!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
            )

            Spacer(modifier = Modifier.height(Spacing.small))

            Text(
                text = buildAnnotatedString {
                    append("Your €${state.donatedAmount} donation supports ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("${state.campaignTitle}.")
                    }
                },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(Spacing.large))

            CampaignProgressCard(state = state)
        }

        PrimaryButton(
            text = "Back to campaigns",
            onClick = onBack,
        )
    }
}

@Composable
private fun CampaignProgressCard(state: DonationSuccessUiState) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(Spacing.large)) {
            Text(
                text = "Campaign progress",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(Spacing.small))
            ProgressBar(progress = state.progress)
            Spacer(modifier = Modifier.height(Spacing.small))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "€${state.raisedAmount} of €${state.goalAmount}",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "${state.progressPercent}%",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun DonationSuccessContentPreview() {
    DiscoverDonateTheme {
        DonationSuccessContent(
            state = DonationSuccessUiState(
                campaignTitle = "Meals for families",
                donatedAmount = 10,
                raisedAmount = 660,
                goalAmount = 1000,
                progress = 0.66f,
                progressPercent = 66,
            ),
            onBack = {},
        )
    }
}