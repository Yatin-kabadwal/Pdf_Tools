package com.pdftools.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.ads.MobileAds
import com.pdftools.app.navigation.NavGraph
import com.pdftools.app.navigation.NavRoutes
import com.pdftools.app.ui.screens.onboarding.isOnboardingDone
import com.pdftools.app.ui.theme.PDFToolsTheme
import com.pdftools.app.utils.InterstitialAdManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        MobileAds.initialize(this)
        InterstitialAdManager.loadAd(this)
        val startDest = if (isOnboardingDone(this)) NavRoutes.HOME
        else NavRoutes.ONBOARDING
        setContent {
            PDFToolsTheme {
                MainScreen(startDestination = startDest)
            }
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun MainScreen(startDestination: String) {
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStack?.destination

    val topLevelRoutes = listOf(
        NavRoutes.HOME,
        NavRoutes.TOOLS,
        NavRoutes.HISTORY
    )
    val currentRoute = currentDestination?.route
    val showBottomBar = currentRoute in topLevelRoutes

    val bottomNavItems = listOf(
        BottomNavItem("Home",    Icons.Filled.Home,    NavRoutes.HOME),
        BottomNavItem("Tools",   Icons.Filled.Build,   NavRoutes.TOOLS),
        BottomNavItem("History", Icons.Filled.History, NavRoutes.HISTORY),
    )

    Scaffold(
        containerColor = Color(0xFF0F0F14),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color(0xFF1A1A24)) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.route
                        } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    // Pop up to start destination clearing back stack
                                    popUpTo(
                                        navController.graph.findStartDestination().id
                                    ) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor   = Color(0xFF7C6FE0),
                                selectedTextColor   = Color(0xFF7C6FE0),
                                unselectedIconColor = Color.White.copy(0.4f),
                                unselectedTextColor = Color.White.copy(0.4f),
                                indicatorColor      = Color(0xFF7C6FE0).copy(0.15f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavGraph(
            navController    = navController,
            startDestination = startDestination,
            modifier         = Modifier.padding(innerPadding)
        )
    }
}