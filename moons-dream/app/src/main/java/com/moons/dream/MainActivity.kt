package com.moons.dream

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BackHand
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.moons.dream.ads.InterstitialAdManager
import com.moons.dream.ui.dream.DreamScreen
import com.moons.dream.ui.dream.DreamViewModel
import com.moons.dream.ui.line.LineDetailScreen
import com.moons.dream.ui.line.LineListScreen
import com.moons.dream.ui.theme.Glass
import com.moons.dream.ui.theme.MoonGlow
import com.moons.dream.ui.theme.MoonSilver
import com.moons.dream.ui.theme.MoonlightBackground
import com.moons.dream.ui.theme.MoonsDreamTheme
import com.moons.dream.ui.tojeong.TojeongScreen

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_OPEN_DREAM = "open_dream"
    }

    private var openDreamSignal by mutableIntStateOf(0)
    private lateinit var interstitialAdManager: InterstitialAdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MoonsDreamApp

        interstitialAdManager = InterstitialAdManager(this)
        interstitialAdManager.preload()

        NotificationHelper.ensureChannel(this)
        if (AlarmStore(this).load().enabled) {
            AlarmScheduler.scheduleNext(this)
        }

        if (intent?.getBooleanExtra(EXTRA_OPEN_DREAM, false) == true) {
            openDreamSignal++
        }

        setContent {
            MoonsDreamTheme {
                MainScaffold(
                    app = app,
                    openDreamSignal = openDreamSignal,
                    interstitialAdManager = interstitialAdManager,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_DREAM, false)) {
            openDreamSignal++
            intent.removeExtra(EXTRA_OPEN_DREAM)
        }
    }
}

private enum class MainTab(val route: String) {
    Dream("dream"),
    Line("line"),
    Tojeong("tojeong"),
}

@Composable
private fun MainScaffold(
    app: MoonsDreamApp,
    openDreamSignal: Int,
    interstitialAdManager: InterstitialAdManager,
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    LaunchedEffect(openDreamSignal) {
        if (openDreamSignal > 0) {
            navController.navigate(MainTab.Dream.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val showBottomBar = currentRoute in setOf(
        MainTab.Dream.route,
        MainTab.Line.route,
        MainTab.Tojeong.route,
    )

    MoonlightBackground {
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Glass.copy(alpha = 0.98f)) {
                    NavigationBarItem(
                        selected = currentRoute == MainTab.Dream.route,
                        onClick = {
                            navController.navigate(MainTab.Dream.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.AutoStories, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_dream)) },
                        colors = moonlightNavigationColors(),
                    )
                    NavigationBarItem(
                        selected = currentRoute == MainTab.Line.route,
                        onClick = {
                            navController.navigate(MainTab.Line.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.BackHand, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_line)) },
                        colors = moonlightNavigationColors(),
                    )
                    NavigationBarItem(
                        selected = currentRoute == MainTab.Tojeong.route,
                        onClick = {
                            navController.navigate(MainTab.Tojeong.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_tojeong)) },
                        colors = moonlightNavigationColors(),
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = MainTab.Dream.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(MainTab.Dream.route) {
                val dreamViewModel: DreamViewModel = viewModel(
                    factory = remember(app) { DreamViewModelFactory(app) },
                )
                DreamScreen(
                    viewModel = dreamViewModel,
                    interstitialAdManager = interstitialAdManager,
                )
            }
            composable(MainTab.Line.route) {
                LineListScreen(
                    app = app,
                    onLineClick = { id ->
                        interstitialAdManager.showThenContinue {
                            navController.navigate("line/$id")
                        }
                    },
                )
            }
            composable("line/{lineId}") { entry ->
                val lineId = entry.arguments?.getString("lineId")?.toIntOrNull() ?: return@composable
                LineDetailScreen(
                    app = app,
                    lineId = lineId,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(MainTab.Tojeong.route) {
                TojeongScreen(
                    app = app,
                    interstitialAdManager = interstitialAdManager,
                )
            }
        }
    }
    }
}

@Composable
private fun moonlightNavigationColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = Color(0xFF17132D),
    selectedTextColor = MoonSilver,
    indicatorColor = MoonGlow,
    unselectedIconColor = Color(0xFF9C9FBA),
    unselectedTextColor = Color(0xFF9C9FBA),
)
