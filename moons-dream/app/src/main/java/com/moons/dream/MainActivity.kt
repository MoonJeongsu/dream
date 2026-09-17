package com.moons.dream

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.moons.dream.ads.InterstitialAdManager
import com.moons.dream.push.FcmNotificationHelper
import com.moons.dream.push.FcmTopicManager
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

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* FCM/로컬 알림 표시에 필요. 거부해도 앱 사용은 가능 */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MoonsDreamApp

        interstitialAdManager = InterstitialAdManager(this)
        interstitialAdManager.initialize()

        NotificationHelper.ensureChannel(this)
        FcmNotificationHelper.ensureChannel(this)
        FcmTopicManager.subscribeDailyTopic()
        requestNotificationPermissionForFcm()

        if (AlarmStore(this).load().enabled) {
            AlarmScheduler.scheduleNext(this)
        }

        handleOpenDreamIntent(intent)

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
        handleOpenDreamIntent(intent)
    }

    private fun requestNotificationPermissionForFcm() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    /**
     * 로컬 PendingIntent 는 boolean, FCM data 페이로드는 string "true".
     * 둘 다 처리하지 않으면 백그라운드 푸시 탭 시 꿈해몽 탭으로 안 넘어간다.
     */
    private fun handleOpenDreamIntent(intent: Intent?) {
        if (intent == null) return
        val open = intent.getBooleanExtra(EXTRA_OPEN_DREAM, false) ||
            intent.getStringExtra(EXTRA_OPEN_DREAM) == "true"
        if (open) {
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
        // 태블릿·폴더블 등 넓은 화면에서 콘텐츠가 과도하게 늘어나지 않도록 중앙 정렬
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            NavHost(
                navController = navController,
                startDestination = MainTab.Dream.route,
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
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
                    val lineId = entry.arguments?.getString("lineId")?.toIntOrNull()
                        ?: return@composable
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
}

@Composable
private fun moonlightNavigationColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = Color(0xFF17132D),
    selectedTextColor = MoonSilver,
    indicatorColor = MoonGlow,
    unselectedIconColor = Color(0xFF9C9FBA),
    unselectedTextColor = Color(0xFF9C9FBA),
)
