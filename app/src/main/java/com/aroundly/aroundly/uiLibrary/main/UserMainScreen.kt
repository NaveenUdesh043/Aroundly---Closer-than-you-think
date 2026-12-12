package com.aroundly.aroundly.uiLibrary.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aroundly.aroundly.domain.model.EquipmentShop
import com.aroundly.aroundly.domain.model.Hotel
import com.aroundly.aroundly.domain.model.PlaceToVisit
import com.aroundly.aroundly.domain.model.Restaurant
import com.aroundly.aroundly.ui.theme.Amber
import com.aroundly.aroundly.ui.theme.BgDark
import com.aroundly.aroundly.ui.theme.BgMid
import com.aroundly.aroundly.ui.theme.White
import com.aroundly.aroundly.ui.theme.White50
import com.aroundly.aroundly.uiLibrary.budget.BudgetScreen
import com.aroundly.aroundly.uiLibrary.dashboard.DashboardScreen
import com.aroundly.aroundly.uiLibrary.map.MapScreen
import com.aroundly.aroundly.uiLibrary.profile.ProfileScreen
import com.aroundly.aroundly.uiLibrary.trips.TripsScreen

private enum class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE("explore", "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    BUDGET("budget", "Budget", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    TRIPS("trips", "Trips", Icons.Filled.Luggage, Icons.Outlined.Luggage),
    PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

/**
 * Main container for the signed-in user experience. Owns the bottom navigation bar and swaps
 * the primary tabs (Home, Explore/map, Budget, Trips, Profile) without leaving this shell.
 */
@Composable
fun UserMainScreen(
    onLogout: () -> Unit,
    onRestaurantClick: (Restaurant) -> Unit,
    onHotelClick: (Hotel) -> Unit,
    onPlaceClick: (PlaceToVisit) -> Unit,
    onEquipmentClick: (EquipmentShop) -> Unit
) {
    val tabNavController = rememberNavController()
    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        containerColor = BgDark,
        bottomBar = {
            BottomBar(
                currentDestination = currentDestination,
                onTabSelected = { tab ->
                    tabNavController.navigate(tab.route) {
                        popUpTo(tabNavController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = BottomTab.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomTab.HOME.route) {
                DashboardScreen(
                    onLogout = onLogout,
                    onRestaurantClick = onRestaurantClick,
                    onHotelClick = onHotelClick,
                    onPlaceClick = onPlaceClick,
                    onEquipmentClick = onEquipmentClick,
                    onMapClick = {
                        tabNavController.navigate(BottomTab.EXPLORE.route) {
                            popUpTo(tabNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(BottomTab.EXPLORE.route) {
                // Explore tab shows the map in-place (no back button needed inside the tab).
                MapScreen(onBack = {})
            }
            composable(BottomTab.BUDGET.route) {
                BudgetScreen()
            }
            composable(BottomTab.TRIPS.route) {
                TripsScreen()
            }
            composable(BottomTab.PROFILE.route) {
                ProfileScreen(onLogout = onLogout)
            }
        }
    }
}

@Composable
private fun BottomBar(
    currentDestination: NavDestination?,
    onTabSelected: (BottomTab) -> Unit
) {
    NavigationBar(
        containerColor = BgMid,
        contentColor = White
    ) {
        BottomTab.entries.forEach { tab ->
            val selected = currentDestination.isOnTab(tab.route)
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BgDark,
                    selectedTextColor = Amber,
                    indicatorColor = Amber,
                    unselectedIconColor = White50,
                    unselectedTextColor = White50,
                    disabledIconColor = White50,
                    disabledTextColor = White50
                )
            )
        }
    }
}

private fun NavDestination?.isOnTab(route: String): Boolean {
    return this?.hierarchy?.any { it.route == route } == true
}
