package com.golnaz.discoverdonate.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.golnaz.discoverdonate.feature.discover.ui.DiscoverScreen
import com.golnaz.discoverdonate.feature.donation.ui.DonationScreen
import com.golnaz.discoverdonate.feature.donation.ui.success.DonationSuccessScreen
import kotlinx.serialization.Serializable

@Serializable
object DiscoverRoute

@Serializable
data class DonationRoute(val campaignId: String)

@Serializable
data class DonationSuccessRoute(val campaignId: String, val donatedAmount: Int)

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = DiscoverRoute) {
        composable<DiscoverRoute> {
            DiscoverScreen(
                onCampaignClick = { campaignId ->
                    navController.navigate(DonationRoute(campaignId))
                },
            )
        }
        composable<DonationRoute> { backStackEntry ->
            val route: DonationRoute = backStackEntry.toRoute()
            DonationScreen(
                campaignId = route.campaignId,
                onBack = { navController.popBackStack() },
                onDonateSuccess = { donatedAmount ->
                    navController.navigate(DonationSuccessRoute(route.campaignId, donatedAmount))
                },
            )
        }
        composable<DonationSuccessRoute> {
            DonationSuccessScreen(
                onBack = { navController.popBackStack(DiscoverRoute, inclusive = false) },
            )
        }
    }
}