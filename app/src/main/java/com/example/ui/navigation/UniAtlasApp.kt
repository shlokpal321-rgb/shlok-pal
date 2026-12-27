package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.CompareFloatingPill
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.CountriesScreen
import com.example.ui.screens.CountryDetailScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.MatcherQuizScreen
import com.example.ui.screens.ShortlistScreen
import com.example.ui.screens.UniversityDetailScreen
import com.example.ui.state.UniAtlasViewModel

object UniAtlasRoutes {
    const val ROUTE_EXPLORE = "explore"
    const val ROUTE_COUNTRIES = "countries"
    const val ROUTE_QUIZ = "quiz"
    const val ROUTE_COMPARE = "compare"
    const val ROUTE_SHORTLIST = "shortlist"
    const val ROUTE_UNIVERSITY_DETAIL = "university_detail/{universityId}"
    const val ROUTE_COUNTRY_DETAIL = "country_detail/{countryCode}"

    fun universityDetail(id: String) = "university_detail/$id"
    fun countryDetail(code: String) = "country_detail/$code"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainTabs = listOf(
    BottomNavTab(
        route = UniAtlasRoutes.ROUTE_EXPLORE,
        label = "Explore",
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_explore"
    ),
    BottomNavTab(
        route = UniAtlasRoutes.ROUTE_COUNTRIES,
        label = "Countries",
        selectedIcon = Icons.Rounded.Public,
        unselectedIcon = Icons.Outlined.Public,
        testTag = "nav_countries"
    ),
    BottomNavTab(
        route = UniAtlasRoutes.ROUTE_QUIZ,
        label = "Quiz",
        selectedIcon = Icons.Rounded.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        testTag = "nav_quiz"
    ),
    BottomNavTab(
        route = UniAtlasRoutes.ROUTE_COMPARE,
        label = "Compare",
        selectedIcon = Icons.Rounded.CompareArrows,
        unselectedIcon = Icons.Outlined.CompareArrows,
        testTag = "nav_compare"
    ),
    BottomNavTab(
        route = UniAtlasRoutes.ROUTE_SHORTLIST,
        label = "Saved",
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_shortlist"
    )
)

@Composable
fun UniAtlasApp(viewModel: UniAtlasViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val compared by viewModel.comparedUniversities.collectAsStateWithLifecycle()
    val bookmarked by viewModel.bookmarkedUniversities.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val showTopLevelChrome = currentRoute in mainTabs.map { it.route }
    val showComparePill = compared.isNotEmpty() &&
        currentRoute != UniAtlasRoutes.ROUTE_COMPARE &&
        showTopLevelChrome

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val badgeCount = when (tab.route) {
                                UniAtlasRoutes.ROUTE_COMPARE -> compared.size
                                UniAtlasRoutes.ROUTE_SHORTLIST -> bookmarked.size
                                else -> 0
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge(
                                                    containerColor = if (tab.route == UniAtlasRoutes.ROUTE_COMPARE)
                                                        MaterialTheme.colorScheme.secondary
                                                    else MaterialTheme.colorScheme.primary
                                                ) {
                                                    Text(badgeCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val badgeCount = when (tab.route) {
                                UniAtlasRoutes.ROUTE_COMPARE -> compared.size
                                UniAtlasRoutes.ROUTE_SHORTLIST -> bookmarked.size
                                else -> 0
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge { Text(badgeCount.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = UniAtlasRoutes.ROUTE_EXPLORE
                    ) {
                        composable(UniAtlasRoutes.ROUTE_EXPLORE) {
                            ExploreScreen(
                                viewModel = viewModel,
                                onUniversityClick = { id ->
                                    navController.navigate(UniAtlasRoutes.universityDetail(id))
                                },
                                onCountryClick = { code ->
                                    navController.navigate(UniAtlasRoutes.countryDetail(code))
                                },
                                onOpenQuiz = {
                                    navController.navigate(UniAtlasRoutes.ROUTE_QUIZ) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable(UniAtlasRoutes.ROUTE_COUNTRIES) {
                            CountriesScreen(
                                viewModel = viewModel,
                                onCountryClick = { code ->
                                    navController.navigate(UniAtlasRoutes.countryDetail(code))
                                }
                            )
                        }

                        composable(UniAtlasRoutes.ROUTE_QUIZ) {
                            MatcherQuizScreen(
                                viewModel = viewModel,
                                onUniversityClick = { id ->
                                    navController.navigate(UniAtlasRoutes.universityDetail(id))
                                },
                                onOpenCompare = {
                                    navController.navigate(UniAtlasRoutes.ROUTE_COMPARE) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable(UniAtlasRoutes.ROUTE_COMPARE) {
                            CompareScreen(
                                viewModel = viewModel,
                                onUniversityClick = { id ->
                                    navController.navigate(UniAtlasRoutes.universityDetail(id))
                                }
                            )
                        }

                        composable(UniAtlasRoutes.ROUTE_SHORTLIST) {
                            ShortlistScreen(
                                viewModel = viewModel,
                                onUniversityClick = { id ->
                                    navController.navigate(UniAtlasRoutes.universityDetail(id))
                                },
                                onOpenExplore = {
                                    navController.navigate(UniAtlasRoutes.ROUTE_EXPLORE) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenCompare = {
                                    navController.navigate(UniAtlasRoutes.ROUTE_COMPARE) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable(
                            route = UniAtlasRoutes.ROUTE_UNIVERSITY_DETAIL,
                            arguments = listOf(navArgument("universityId") { type = NavType.StringType })
                        ) { entry ->
                            val id = entry.arguments?.getString("universityId").orEmpty()
                            UniversityDetailScreen(
                                universityId = id,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onCountryClick = { code ->
                                    navController.navigate(UniAtlasRoutes.countryDetail(code))
                                },
                                onOpenCompare = {
                                    navController.navigate(UniAtlasRoutes.ROUTE_COMPARE) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(
                            route = UniAtlasRoutes.ROUTE_COUNTRY_DETAIL,
                            arguments = listOf(navArgument("countryCode") { type = NavType.StringType })
                        ) { entry ->
                            val code = entry.arguments?.getString("countryCode").orEmpty()
                            CountryDetailScreen(
                                countryCode = code,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onUniversityClick = { id ->
                                    navController.navigate(UniAtlasRoutes.universityDetail(id))
                                },
                                onBrowseAllInCountry = { c ->
                                    viewModel.selectCountry(c)
                                    navController.navigate(UniAtlasRoutes.ROUTE_EXPLORE) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = showComparePill && currentRoute != UniAtlasRoutes.ROUTE_QUIZ,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut(),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 14.dp)
                    ) {
                        CompareFloatingPill(
                            count = compared.size,
                            onClick = {
                                navController.navigate(UniAtlasRoutes.ROUTE_COMPARE) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
