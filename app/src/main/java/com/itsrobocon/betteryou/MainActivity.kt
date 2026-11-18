package com.itsrobocon.betteryou

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.itsrobocon.betteryou.feature_core.nav.HomeScreenRoute
import com.itsrobocon.betteryou.feature_core.nav.SetupScreenRoute
import com.itsrobocon.betteryou.feature_core.nav.SplashScreenRoute
import com.itsrobocon.betteryou.feature_splash.ui.SplashScreen
import com.itsrobocon.betteryou.feature_splash.ui.SplashScreenViewModel
import com.itsrobocon.betteryou.feature_core.theme.BetterYouTheme
import com.itsrobocon.betteryou.feature_home.ui.HomeScreen
import com.itsrobocon.betteryou.feature_setup.ui.SetupScreen
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val splashScreenViewModel: SplashScreenViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BetterYouTheme {
                val navController = rememberNavController()
                val uiState by splashScreenViewModel.uiState.collectAsStateWithLifecycle()

                Scaffold(
                    contentWindowInsets = WindowInsets(0),
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = SplashScreenRoute,
                        modifier = Modifier.padding(innerPadding),
                    ) {
                        composable<SplashScreenRoute> {
                            SplashScreen(
                                uiState = uiState,
                                onNavigateToSetup = {
                                    navController.navigate(SetupScreenRoute) {
                                        popUpTo<SplashScreenRoute> { inclusive = true }
                                    }
                                },
                                onNavigateToHome = {
                                    navController.navigate(HomeScreenRoute) {
                                        popUpTo<SplashScreenRoute> { inclusive = true }
                                    }
                                },
                            )
                        }
                        composable<SetupScreenRoute> {
                            SetupScreen(
                                onNavigateToHome = {
                                    navController.navigate(HomeScreenRoute) {
                                        popUpTo<SplashScreenRoute> { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable<HomeScreenRoute> {
                            HomeScreen()
                        }
                    }
                }
            }
        }
    }
}