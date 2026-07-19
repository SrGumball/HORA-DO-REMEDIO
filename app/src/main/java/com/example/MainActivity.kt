package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.example.ui.MedicineViewModel
import com.example.ui.screens.*
import com.example.ui.theme.HoraDoRemedioTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MedicineViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Firebase programmatically using user config to avoid crashes and build issues
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setApiKey("AIzaSyBIBKmn6I97ab8MbwhSg0s2oNwRJRST9h4")
                    .setProjectId("horadoremedio-e44bc")
                    .setStorageBucket("horadoremedio-e44bc.firebasestorage.app")
                    .setApplicationId("1:1060743914195:web:584c35be829bd678d12a26")
                    .setGcmSenderId("1060743914195")
                    .build()
                FirebaseApp.initializeApp(this, options)
                android.util.Log.d("FirebaseInit", "Firebase initialized successfully programmatically!")
            } else {
                android.util.Log.d("FirebaseInit", "Firebase already initialized.")
            }
        } catch (e: Exception) {
            android.util.Log.e("FirebaseInit", "Error initializing Firebase programmatically", e)
        }

        enableEdgeToEdge()
        setContent {
            val userThemePref by viewModel.userThemePreference.collectAsState()
            val systemInDark = androidx.compose.foundation.isSystemInDarkTheme()
            val isDark = userThemePref ?: systemInDark
            
            // Check Google Login state
            val isLoggedIn by viewModel.isUserLoggedIn.collectAsState()

            HoraDoRemedioTheme(darkTheme = isDark) {
                if (isLoggedIn) {
                    MainAppScreen(viewModel = viewModel)
                } else {
                    LoginScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: MedicineViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navigationItems = listOf(
        NavigationItem("dashboard", "Início", Icons.Default.Home),
        NavigationItem("birth_control", "Pílulas", Icons.Default.Favorite),
        NavigationItem("history", "Histórico", Icons.Default.BarChart),
        NavigationItem("profiles", "Família", Icons.Default.Group)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            // Only show bottom navigation on standard tab screens
            val isMainTab = navigationItems.any { it.route == currentRoute }
            if (isMainTab) {
                NavigationBar {
                    navigationItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToAddMedicine = { navController.navigate("add_edit/-1") },
                    onNavigateToEditMedicine = { medicineId -> navController.navigate("add_edit/$medicineId") },
                    onNavigateToPremium = { navController.navigate("premium") }
                )
            }

            composable("birth_control") {
                BirthControlScreen(
                    viewModel = viewModel,
                    onNavigateToAddBirthControl = { navController.navigate("add_edit/-1?isBirthControl=true") },
                    onNavigateToEditMedicine = { medicineId -> navController.navigate("add_edit/$medicineId?isBirthControl=true") }
                )
            }

            composable("history") {
                HistoryScreen(
                    viewModel = viewModel,
                    onNavigateToPremium = { navController.navigate("premium") }
                )
            }

            composable("profiles") {
                ProfilesScreen(viewModel = viewModel)
            }

            composable(
                route = "add_edit/{medicineId}?isBirthControl={isBirthControl}",
                arguments = listOf(
                    navArgument("medicineId") { type = NavType.IntType },
                    navArgument("isBirthControl") { type = NavType.BoolType; defaultValue = false }
                )
            ) { backStackEntry ->
                val medicineId = backStackEntry.arguments?.getInt("medicineId") ?: -1
                val isBirthControl = backStackEntry.arguments?.getBoolean("isBirthControl") ?: false
                AddEditMedicineScreen(
                    viewModel = viewModel,
                    medicineId = medicineId,
                    isBirthControl = isBirthControl,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("premium") {
                PremiumScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
