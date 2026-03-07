// ui/navigation/NavGraph.kt
// Defines all navigation routes and the full NavHost for the app.
// Checks isLoggedIn to route to Onboarding vs main app.
// Also handles the "SHOW_BLOCK_SCREEN" intent from the BlockingAccessibilityService.

package com.vouch.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.*
import androidx.navigation.compose.*
import com.vouch.app.ui.components.BottomNavBar
import com.vouch.app.ui.screens.auth.LoginScreen
import com.vouch.app.ui.screens.auth.SignupScreen
import com.vouch.app.ui.screens.feed.WalkOfShameScreen
import com.vouch.app.ui.screens.friends.FriendsScreen
import com.vouch.app.ui.screens.home.HomeScreen
import com.vouch.app.ui.screens.leaderboard.LeaderboardScreen
import com.vouch.app.ui.screens.limits.LimitsScreen
import com.vouch.app.ui.screens.onboarding.OnboardingScreen
import com.vouch.app.ui.screens.profile.ProfileScreen
import com.vouch.app.ui.screens.requests.IncomingRequestsScreen
import com.vouch.app.ui.screens.requests.RequestDetailScreen
import com.vouch.app.ui.screens.settings.SettingsScreen
import com.vouch.app.ui.screens.unlock.BlockScreen
import com.vouch.app.ui.screens.unlock.UnlockRequestScreen

// All navigation destinations
sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
    object Friends : Screen("friends")
    object Requests : Screen("requests")
    object RequestDetail : Screen("requests/{requestId}") {
        fun withId(id: String) = "requests/$id"
    }
    object Leaderboard : Screen("leaderboard")
    object Profile : Screen("profile")
    object Limits : Screen("limits")
    object Feed : Screen("feed")
    object Settings : Screen("settings")
    object BlockScreen : Screen("block/{packageName}") {
        fun withPackage(pkg: String) = "block/$pkg"
    }
    object UnlockRequest : Screen("unlock-request/{packageName}?emergency={emergency}") {
        fun withPackage(pkg: String, emergency: Boolean = false) =
            "unlock-request/$pkg?emergency=$emergency"
    }
}

// Screens that show the bottom nav bar
private val bottomNavRoutes = setOf(
    Screen.Home.route, Screen.Friends.route, Screen.Requests.route,
    Screen.Leaderboard.route, Screen.Profile.route
)

@Composable
fun NavGraph(isLoggedIn: Boolean) {
    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    val startDestination = when {
        !isLoggedIn -> Screen.Onboarding.route
        else -> Screen.Home.route
    }

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomNavRoutes) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { screen ->
                        navController.navigate(screen.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onNavigateToLogin = { navController.navigate(Screen.Login.route) }
                )
            }
            composable(Screen.Login.route) {
                LoginScreen(
                    onNavigateToSignup = { navController.navigate(Screen.Signup.route) },
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Signup.route) {
                SignupScreen(
                    onSignupSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToLimits = { navController.navigate(Screen.Limits.route) },
                    onNavigateToFeed = { navController.navigate(Screen.Feed.route) },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) }
                )
            }
            composable(Screen.Friends.route) {
                FriendsScreen()
            }
            composable(Screen.Requests.route) {
                IncomingRequestsScreen(
                    onNavigateToDetail = { id -> navController.navigate(Screen.RequestDetail.withId(id)) }
                )
            }
            composable(
                Screen.RequestDetail.route,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { backStack ->
                val requestId = backStack.arguments?.getString("requestId") ?: return@composable
                RequestDetailScreen(
                    requestId = requestId,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Leaderboard.route) {
                LeaderboardScreen()
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onLogout = {
                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Limits.route) {
                LimitsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Feed.route) {
                WalkOfShameScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(
                Screen.BlockScreen.route,
                arguments = listOf(navArgument("packageName") { type = NavType.StringType })
            ) { backStack ->
                val pkg = backStack.arguments?.getString("packageName") ?: ""
                BlockScreen(
                    blockedPackage = pkg,
                    onRequestMoreTime = { navController.navigate(Screen.UnlockRequest.withPackage(pkg)) },
                    onEmergencyUnlock = { navController.navigate(Screen.UnlockRequest.withPackage(pkg, true)) }
                )
            }
            composable(
                Screen.UnlockRequest.route,
                arguments = listOf(
                    navArgument("packageName") { type = NavType.StringType },
                    navArgument("emergency") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStack ->
                val pkg = backStack.arguments?.getString("packageName") ?: ""
                val isEmergency = backStack.arguments?.getBoolean("emergency") ?: false
                UnlockRequestScreen(
                    blockedPackage = pkg,
                    isEmergency = isEmergency,
                    onRequestSent = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
