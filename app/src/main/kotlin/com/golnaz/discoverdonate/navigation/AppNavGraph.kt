package com.golnaz.discoverdonate.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.golnaz.discoverdonate.feature.discover.ui.DiscoverScreen
import com.golnaz.discoverdonate.feature.donation.ui.DonationScreen
import kotlinx.serialization.Serializable

@Serializable
object DiscoverRoute

@Serializable
data class DonationRoute(val campaignId: String)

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
            DonationScreen(campaignId = route.campaignId)
        }
    }
}