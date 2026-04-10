package nl.hva.myplaces

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Signpost
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.android.libraries.places.api.Places
import dagger.hilt.android.AndroidEntryPoint
import nl.hva.myplaces.ui.components.BottomNavBar
import nl.hva.myplaces.ui.components.BottomNavItem
//import nl.hva.myplaces.ui.model.BottomNavBarItems
//import nl.hva.myplaces.ui.model.BottomNavItem
import nl.hva.myplaces.ui.screens.HomeScreen
import nl.hva.myplaces.ui.screens.locations.LocationDetailsScreen
import nl.hva.myplaces.ui.screens.locations.LocationsScreens
//import nl.hva.myplaces.ui.screens.AccountScreen
import nl.hva.myplaces.ui.screens.ProfileScreen
import nl.hva.myplaces.ui.screens.SettingsScreen
import nl.hva.myplaces.ui.screens.authentication.SignInScreen
import nl.hva.myplaces.ui.screens.authentication.SignUpScreen
import nl.hva.myplaces.viewmodel.authentication.AuthViewModel
import nl.hva.myplaces.ui.screens.locations.SavedLocationsScreen
import nl.hva.myplaces.ui.theme.MyPlacesTheme
import nl.hva.myplaces.ui.theme.backgroundLightMode


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Define a variable to hold the Places API key.
        val apiKey = getString(R.string.google_maps_key)

        // Log an error if apiKey is not set.
        if (apiKey.isEmpty() ) {
            Log.e("Places test", "No api key")
            finish()
            return
        }

        // Initialize the SDK
        Places.initializeWithNewPlacesApiEnabled(applicationContext, apiKey)

        setContent {
            MyPlacesTheme(dynamicColor = false) {
                enableEdgeToEdge()
                App()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val navController = rememberNavController()


    val bottomNavItems = listOf(
        BottomNavItem("Home", "home", Icons.Default.Home),
        BottomNavItem(
            title = "Locations",
            route = LocationsScreens.SavedLocations.route,
            icon = Icons.Outlined.Signpost
        ),
        BottomNavItem("Settings", "settings", Icons.Default.Settings)
    )
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    val showBottomBar =
        bottomNavItems.any { currentRoute == it.route } ||
                currentRoute?.startsWith("location") == true
    if (showBottomBar) {
        BottomNavBar(navController, bottomNavItems)
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
            BottomNavBar(navController, bottomNavItems)
            }

        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "signin",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("signIn") {
                val authViewModel: AuthViewModel = viewModel()
                SignInScreen(
                    viewModel = authViewModel,
                    onSignUp = { navController.navigate("signUp") },
                    onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("signIn") { inclusive = true }
                        }
                    }
                )
            }

            composable("signUp") {
                val authViewModel: AuthViewModel = viewModel()
                SignUpScreen(
                    viewModel = authViewModel,
                    onSignIn = { navController.navigate("signIn") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("home") {
                HomeScreen(onSettingsClick = { navController.navigate("settings") })
            }

            composable("settings") {
                SettingsScreen(
                    profileSheet = { onClose ->
                        ProfileScreen(
                            onClose = { onClose() },
                            onSubmit = { onClose() }
                        )
                    }
                )
            }
            composable(LocationsScreens.SavedLocations.route) { SavedLocationsScreen(navController) }
            composable(
                LocationsScreens.LocationDetails.route,
                arguments = listOf(
                    navArgument("locationId") {type = NavType.StringType}
                )
            ) { backStackEntry ->
                val locationId = backStackEntry.arguments?.getString("locationId")!!
                LocationDetailsScreen(
                    navController = navController,
                    locationId = locationId
                )
            }
        }
    }
}
