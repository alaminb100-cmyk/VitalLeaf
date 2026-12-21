package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.VitalLeafViewModel
import com.example.ui.components.BreathingGuideBottomSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.TipDetailScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.VitalLeafTheme

object AppRoutes {
    const val TODAY = "today"
    const val EXPLORE = "explore"
    const val SAVED = "saved"
    const val DETAIL = "detail/{tipId}"

    fun detail(tipId: String): String = "detail/$tipId"
}

private enum class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    TODAY(
        route = AppRoutes.TODAY,
        labelRes = R.string.nav_today,
        selectedIcon = Icons.Rounded.Spa,
        unselectedIcon = Icons.Outlined.Spa,
        testTag = "nav_today",
    ),
    EXPLORE(
        route = AppRoutes.EXPLORE,
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_explore",
    ),
    SAVED(
        route = AppRoutes.SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_saved",
    ),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VitalLeafTheme {
                VitalLeafApp()
            }
        }
    }
}

@Composable
private fun VitalLeafApp(
    viewModel: VitalLeafViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isDetailRoute = currentDestination?.route?.startsWith("detail/") == true

    val navigateToTop: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail && !isDetailRoute) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && !isDetailRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.statusBars,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        TopDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (uiState.isLoading) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.TODAY,
                            enterTransition = { fadeIn(tween(220)) },
                            exitTransition = { fadeOut(tween(180)) },
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            composable(AppRoutes.TODAY) {
                                TodayScreen(
                                    uiState = uiState,
                                    onOpenTip = { tipId ->
                                        navController.navigate(AppRoutes.detail(tipId))
                                    },
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onShuffleTip = viewModel::shuffleFeaturedTip,
                                    onSelectHomeFilter = viewModel::selectHomeFilter,
                                    onBrowseCategory = { category ->
                                        viewModel.selectCategory(category)
                                        navigateToTop(AppRoutes.EXPLORE)
                                    },
                                    onAddWater = viewModel::addWaterGlass,
                                    onRemoveWater = viewModel::removeWaterGlass,
                                    onOpenBreathing = viewModel::openBreathingSheet,
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                                )
                            }

                            composable(AppRoutes.EXPLORE) {
                                ExploreScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSelectSortMode = viewModel::selectSortMode,
                                    onOpenTip = { tipId ->
                                        navController.navigate(AppRoutes.detail(tipId))
                                    },
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onOpenBreathing = viewModel::openBreathingSheet,
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                                )
                            }

                            composable(AppRoutes.SAVED) {
                                SavedScreen(
                                    uiState = uiState,
                                    onSelectTab = viewModel::selectSavedTab,
                                    onOpenTip = { tipId ->
                                        navController.navigate(AppRoutes.detail(tipId))
                                    },
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onGoToExplore = { navigateToTop(AppRoutes.EXPLORE) },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                                )
                            }

                            composable(
                                route = AppRoutes.DETAIL,
                                arguments = listOf(
                                    navArgument("tipId") { type = NavType.StringType },
                                ),
                                enterTransition = {
                                    slideIntoContainer(
                                        AnimatedContentTransitionScope.SlideDirection.Start,
                                        animationSpec = tween(260),
                                    ) + fadeIn(tween(200))
                                },
                                popExitTransition = {
                                    slideOutOfContainer(
                                        AnimatedContentTransitionScope.SlideDirection.End,
                                        animationSpec = tween(240),
                                    ) + fadeOut(tween(180))
                                },
                            ) { backStackEntry ->
                                val tipId = backStackEntry.arguments?.getString("tipId").orEmpty()
                                val tip = uiState.allTips.firstOrNull { it.id == tipId }
                                if (tip != null) {
                                    TipDetailScreen(
                                        tip = tip,
                                        todayEpochDay = uiState.todayEpochDay,
                                        checkedSteps = uiState.checkedStepsByTip[tip.id].orEmpty(),
                                        onBack = { navController.popBackStack() },
                                        onMarkRead = { viewModel.markRead(tip.id) },
                                        onToggleBookmark = { viewModel.toggleBookmark(tip) },
                                        onToggleCompletedToday = { viewModel.toggleCompletedToday(tip) },
                                        onToggleStepCheck = { index ->
                                            viewModel.toggleStepCheck(tip.id, index)
                                        },
                                        onOpenBreathing = viewModel::openBreathingSheet,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showBreathingSheet) {
        BreathingGuideBottomSheet(onDismiss = viewModel::closeBreathingSheet)
    }
}
