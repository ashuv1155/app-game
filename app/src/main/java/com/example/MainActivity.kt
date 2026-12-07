package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.game.LevelCatalog
import com.example.ui.FireflyViewModel
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.GardenHubScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TutorialScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.FireflyFlowTheme
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightSurface
import com.example.ui.theme.LocalFireflyColors
import com.example.ui.theme.ThemePreference

object Routes {
    const val HUB = "garden_hub"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val TUTORIAL = "tutorial"
    const val PLAY = "play/{levelId}"

    fun play(levelId: Int): String = "play/$levelId"
}

private data class HubTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: FireflyViewModel = viewModel()
            val progress by viewModel.progress.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (progress.themePreference) {
                ThemePreference.SYSTEM -> systemDark
                ThemePreference.DARK -> true
                ThemePreference.LIGHT -> false
            }

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, DarkBackground.toArgb())
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(DarkSurface.copy(alpha = 0.0f).toArgb())
                    } else {
                        SystemBarStyle.light(LightSurface.copy(alpha = 0.0f).toArgb(), DarkBackground.toArgb())
                    }
                )
            }

            FireflyFlowTheme(themePreference = progress.themePreference) {
                FireflyFlowApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun FireflyFlowApp(viewModel: FireflyViewModel = viewModel()) {
    val navController = rememberNavController()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val hubTabs = listOf(
        HubTab(Routes.HUB, R.string.nav_play, Icons.Rounded.Park, Icons.Outlined.Park, "tab_garden"),
        HubTab(Routes.PROGRESS, R.string.nav_progress, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_progress"),
        HubTab(Routes.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "tab_settings")
    )

    val showBottomBar = currentRoute in setOf(Routes.HUB, Routes.PROGRESS, Routes.SETTINGS)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HUB,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Routes.HUB) {
                    // Full-bleed S-wave hero extends smoothly behind status bar
                    GardenHubScreen(
                        progress = progress,
                        onSelectLevel = { levelId ->
                            if (progress.isLevelUnlocked(levelId)) {
                                navController.navigate(Routes.play(levelId))
                            }
                        },
                        onPlayDaily = {
                            navController.navigate(Routes.play(LevelCatalog.DAILY_LEVEL_ID))
                        },
                        onOpenTutorial = {
                            navController.navigate(Routes.TUTORIAL)
                        },
                        onQuickToggleTheme = {
                            val next = when (progress.themePreference) {
                                ThemePreference.DARK -> ThemePreference.LIGHT
                                ThemePreference.LIGHT -> ThemePreference.DARK
                                ThemePreference.SYSTEM -> ThemePreference.LIGHT
                            }
                            viewModel.setThemePreference(next)
                        }
                    )
                }

                composable(Routes.PROGRESS) {
                    ProgressScreen(
                        progress = progress,
                        onPlayLevel = { levelId ->
                            if (progress.isLevelUnlocked(levelId)) {
                                navController.navigate(Routes.play(levelId))
                            }
                        },
                        onBack = {
                            navController.navigate(Routes.HUB) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        progress = progress,
                        onSelectTheme = viewModel::setThemePreference,
                        onToggleSound = viewModel::toggleSound,
                        onToggleVibration = viewModel::toggleVibration,
                        onOpenTutorial = {
                            navController.navigate(Routes.TUTORIAL)
                        },
                        onResetProgress = viewModel::resetProgress,
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                composable(Routes.TUTORIAL) {
                    TutorialScreen(
                        onBack = { navController.popBackStack() },
                        onStartPlaying = {
                            viewModel.markTutorialSeen()
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = Routes.PLAY,
                    arguments = listOf(navArgument("levelId") { type = NavType.IntType })
                ) { entry ->
                    val requestedId = entry.arguments?.getInt("levelId") ?: 1
                    LaunchedEffect(requestedId) {
                        val safeId = when {
                            requestedId == LevelCatalog.DAILY_LEVEL_ID -> LevelCatalog.DAILY_LEVEL_ID
                            progress.isLevelUnlocked(requestedId) -> requestedId
                            else -> progress.highestUnlockedLevelId(LevelCatalog.TOTAL_LEVELS)
                        }
                        viewModel.loadLevel(safeId)
                    }
                    GameplayScreen(
                        state = gameState,
                        onRotateTile = viewModel::rotateTile,
                        onTestPath = viewModel::testPath,
                        onUndo = viewModel::undo,
                        onRestart = viewModel::restart,
                        onHint = viewModel::useHint,
                        onNextLevel = { nextId ->
                            navController.navigate(Routes.play(nextId)) {
                                popUpTo(Routes.HUB) { inclusive = false }
                            }
                        },
                        onBackToLevels = {
                            navController.popBackStack(Routes.HUB, inclusive = false)
                        },
                        onOpenTutorial = {
                            navController.navigate(Routes.TUTORIAL)
                        },
                        onDismissWinSheet = viewModel::dismissWinSheet,
                        onDismissFeedback = viewModel::dismissFeedbackBanner
                    )
                }
            }

            if (showBottomBar) {
                IllustratedFloatingDock(
                    tabs = hubTabs,
                    currentRoute = currentRoute,
                    onSelectTab = { tabRoute ->
                        navController.navigate(tabRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun IllustratedFloatingDock(
    tabs: List<HubTab>,
    currentRoute: String?,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val dockShape = RoundedCornerShape(50)
    val dockSurfaceColor = if (colors.isDark) {
        Color(0xFF141C33).copy(alpha = 0.94f)
    } else {
        Color.White
    }

    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = dockShape,
            color = dockSurfaceColor,
            modifier = Modifier
                .widthIn(max = 360.dp)
                .shadow(
                    elevation = if (colors.isDark) 20.dp else 14.dp,
                    shape = dockShape,
                    ambientColor = if (colors.isDark) colors.tealAccent.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.16f)
                )
                .border(1.dp, colors.cardBorder, dockShape)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val label = stringResource(tab.labelRes)

                    val activeBg = if (colors.isDark) {
                        colors.tealAccent.copy(alpha = 0.26f)
                    } else {
                        colors.tealAccent.copy(alpha = 0.15f)
                    }
                    val activeBorder = if (colors.isDark) {
                        colors.tealAccent.copy(alpha = 0.65f)
                    } else {
                        colors.tealAccent.copy(alpha = 0.28f)
                    }
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) activeBg else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "dock_pill_${tab.route}"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) colors.tealAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "dock_fg_${tab.route}"
                    )
                    val textTint by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "dock_tx_${tab.route}"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(50))
                            .background(pillColor)
                            .then(
                                if (selected) Modifier.border(1.dp, activeBorder, RoundedCornerShape(50))
                                else Modifier
                            )
                            .clickable(role = Role.Tab) { onSelectTab(tab.route) }
                            .testTag(tab.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = label,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                letterSpacing = 0.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = textTint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
