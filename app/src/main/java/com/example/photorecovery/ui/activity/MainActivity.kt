package com.example.photorecovery.ui.activity

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.animal_ringtone.ui.navigation.Graph
import com.example.animal_ringtone.ui.navigation.Screen
import com.example.photorecovery.data.model.ScanMode
import com.example.photorecovery.ui.screen.home.HomeScreen
import com.example.photorecovery.ui.screen.language.LanguageScreen
import com.example.photorecovery.ui.screen.onboarding.OnBoardingScreen
import com.example.photorecovery.ui.screen.requestpermission.RequestPermissionScreen
import com.example.photorecovery.ui.screen.resultscan.ResultScanScreen
import com.example.photorecovery.ui.screen.scan.ScanScreen
import com.example.photorecovery.ui.screen.setting.SettingScreen
import com.example.photorecovery.ui.viewmodel.HomeViewModel
import com.example.photorecovery.ui.screen.splash.SplashScreen
import com.example.photorecovery.ui.viewmodel.RecoveryViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setHideNavigationBar()

        setContent {
            MainScreen()
        }
    }

    private fun setHideNavigationBar() {

        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.apply {
                navigationBarColor = android.graphics.Color.TRANSPARENT

                decorView.windowInsetsController?.apply {
                    hide(WindowInsets.Type.navigationBars())

                    systemBarsBehavior =
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            }
            window.decorView.setOnSystemUiVisibilityChangeListener { visibility ->
                lifecycleScope.launch {
                    delay(3000)
                    window.apply {
                        navigationBarColor = android.graphics.Color.TRANSPARENT

                        decorView.windowInsetsController?.apply {
                            hide(WindowInsets.Type.navigationBars())

                            systemBarsBehavior =
                                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        }
                    }
                }
            }
        } else {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            window.decorView.setOnSystemUiVisibilityChangeListener { visibility ->
                lifecycleScope.launch {
                    delay(3000)
                    window.decorView.systemUiVisibility =
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

                    window.navigationBarColor = android.graphics.Color.TRANSPARENT
                }
            }
        }
        supportActionBar?.hide()
    }
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                navController = navController
            )
        }

        composable(Screen.Language.route) {
            LanguageScreen(
                navController = navController
            )
        }

        composable(Screen.Onboarding.route) {
            OnBoardingScreen(
                navController = navController
            )
        }
        composable(Screen.RequestPermission.route) {
            RequestPermissionScreen(
                navController = navController
            )
        }

        composable(Screen.Setting.route) {
            SettingScreen(
                navController = navController
            )
        }
        navigation(
            route = Graph.Scan.route,
            startDestination = Screen.Home.route
        ) {
            composable(Screen.Home.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Graph.Scan.route)
                }
                val homeViewModel: HomeViewModel = hiltViewModel(parentEntry)
                HomeScreen(
                    navController = navController,
                    homeViewModel = homeViewModel
                )
            }

            composable(
                route = "scan/{mode}",
                arguments = listOf(navArgument("mode") { type = NavType.StringType })
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Graph.Scan.route)
                }
                val recoveryViewModel: RecoveryViewModel = hiltViewModel(parentEntry)
                val mode = remember(backStackEntry) {
                    backStackEntry.arguments?.getString("mode")
                        ?.let { runCatching { ScanMode.valueOf(it) }.getOrNull() }
                        ?: ScanMode.IMAGE
                }
                ScanScreen(
                    navController = navController,
                    mode = mode,
                    recoveryViewModel = recoveryViewModel
                )
            }

            composable(Screen.ResultScan.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(Graph.Scan.route)
                }
                val recoveryViewModel: RecoveryViewModel = hiltViewModel(parentEntry)
                ResultScanScreen(navController, recoveryViewModel)
            }
        }
    }
}