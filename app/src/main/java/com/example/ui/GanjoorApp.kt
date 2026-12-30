package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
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
import com.example.AppContainer
import com.example.data.local.ReaderSettings
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.ReaderAppearanceDialog
import com.example.ui.screens.CategoryScreen
import com.example.ui.screens.FaalScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PoemScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.viewmodel.CategoryViewModel
import com.example.ui.viewmodel.DownloadsAndFavoritesViewModel
import com.example.ui.viewmodel.FaalViewModel
import com.example.ui.viewmodel.HomeViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.PoemViewModel
import com.example.ui.viewmodel.SearchViewModel

object Routes {
    const val HOME = "home"
    const val FAAL = "faal"
    const val SEARCH = "search"
    const val LIBRARY = "library"
    const val POET = "poet/{poetId}"
    const val CATEGORY = "category/{catId}/{poetId}"
    const val POEM = "poem/{poemId}"

    fun poet(poetId: Int) = "poet/$poetId"
    fun category(catId: Int, poetId: Int) = "category/$catId/$poetId"
    fun poem(poemId: Int) = "poem/$poemId"
}

private data class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    TopDestination(
        route = Routes.HOME,
        label = "شاعران",
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_home"
    ),
    TopDestination(
        route = Routes.FAAL,
        label = "فال حافظ",
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_faal"
    ),
    TopDestination(
        route = Routes.SEARCH,
        label = "جستجو",
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_search"
    ),
    TopDestination(
        route = Routes.LIBRARY,
        label = "کتابخانه",
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        testTag = "nav_library"
    )
)

@Composable
fun GanjoorApp(
    container: AppContainer,
    mainViewModel: MainViewModel,
    readerSettings: ReaderSettings
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevel = topDestinations.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }

    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    val updateState by mainViewModel.updateState.collectAsStateWithLifecycle()

    // Shared ViewModels for top-level tabs to preserve state cleanly
    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(container))
    val faalViewModel: FaalViewModel = viewModel(factory = FaalViewModel.factory(container))
    val searchViewModel: SearchViewModel = viewModel(factory = SearchViewModel.factory(container))
    val libraryViewModel: DownloadsAndFavoritesViewModel =
        viewModel(factory = DownloadsAndFavoritesViewModel.factory(container))

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (isTopLevel && !useNavRail) {
                    NavigationBar {
                        topDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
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
                if (isTopLevel && useNavRail) {
                    NavigationRail {
                        topDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            val state by homeViewModel.uiState.collectAsStateWithLifecycle()
                            HomeScreen(
                                uiState = state,
                                updateState = updateState,
                                dismissedUpdateVersionCode = readerSettings.dismissedUpdateVersionCode,
                                onPoetClick = { poet -> navController.navigate(Routes.poet(poet.id)) },
                                onDownloadPoet = { poet -> homeViewModel.downloadPoet(poet) },
                                onCancelDownload = { key -> homeViewModel.cancelDownload(key) },
                                onFilterQueryChange = homeViewModel::setFilterQuery,
                                onToggleOfflineOnly = homeViewModel::setShowDownloadedOnly,
                                onRefresh = { homeViewModel.refreshPoets(initial = false) },
                                onOpenSearch = {
                                    navController.navigate(Routes.SEARCH) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenFaal = {
                                    navController.navigate(Routes.FAAL) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenRandomPoem = {
                                    faalViewModel.takeRandomPoem()
                                    navController.navigate(Routes.FAAL) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenAppearanceSettings = { showAppearanceDialog = true },
                                onOpenUpdateDialog = { showUpdateDialog = true },
                                onStartUpdateDownload = mainViewModel::startUpdateDownload,
                                onCancelUpdateDownload = mainViewModel::cancelUpdateDownload,
                                onInstallUpdate = mainViewModel::installDownloadedUpdate,
                                onDismissUpdate = mainViewModel::dismissUpdateBanner
                            )
                        }

                        composable(Routes.FAAL) {
                            val state by faalViewModel.uiState.collectAsStateWithLifecycle()
                            FaalScreen(
                                uiState = state,
                                onIntentionChange = faalViewModel::setIntention,
                                onTakeFaal = faalViewModel::takeHafezFaal,
                                onTakeRandom = { faalViewModel.takeRandomPoem() },
                                onOpenPoem = { poemId -> navController.navigate(Routes.poem(poemId)) }
                            )
                        }

                        composable(Routes.SEARCH) {
                            val state by searchViewModel.uiState.collectAsStateWithLifecycle()
                            SearchScreen(
                                uiState = state,
                                onQueryChange = searchViewModel::setQuery,
                                onSearchSubmit = { searchViewModel.performSearch(resetPage = true) },
                                onLoadMore = { searchViewModel.performSearch(resetPage = false) },
                                onSelectPoet = searchViewModel::selectPoet,
                                onSelectMode = searchViewModel::setSearchMode,
                                onResultClick = { item -> navController.navigate(Routes.poem(item.poemId)) }
                            )
                        }

                        composable(Routes.LIBRARY) {
                            val state by libraryViewModel.uiState.collectAsStateWithLifecycle()
                            LibraryScreen(
                                uiState = state,
                                onOpenPoem = { poemId -> navController.navigate(Routes.poem(poemId)) },
                                onOpenPoet = { poet -> navController.navigate(Routes.poet(poet.id)) },
                                onRemoveFavorite = libraryViewModel::removeFavorite,
                                onUpdatePoetDownload = libraryViewModel::downloadPoet,
                                onDeletePoetDownload = libraryViewModel::deletePoetDownloads,
                                onCancelDownload = libraryViewModel::cancelDownload
                            )
                        }

                        composable(
                            route = Routes.POET,
                            arguments = listOf(navArgument("poetId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val poetId = backStackEntry.arguments?.getInt("poetId") ?: 0
                            val categoryViewModel: CategoryViewModel =
                                viewModel(factory = CategoryViewModel.factory(container))
                            val state by categoryViewModel.uiState.collectAsStateWithLifecycle()

                            LaunchedEffect(poetId) {
                                categoryViewModel.loadPoetRoot(poetId)
                            }

                            CategoryScreen(
                                uiState = state,
                                onBack = { navController.popBackStack() },
                                onHomeClick = {
                                    navController.popBackStack(Routes.HOME, inclusive = false)
                                },
                                onBreadcrumbClick = { targetCatId ->
                                    navController.navigate(Routes.category(targetCatId, poetId))
                                },
                                onSubCategoryClick = { sub, pId ->
                                    navController.navigate(Routes.category(sub.id, pId ?: poetId))
                                },
                                onPoemClick = { poem -> navController.navigate(Routes.poem(poem.id)) },
                                onDownloadPoet = categoryViewModel::downloadFullPoet,
                                onDownloadCategory = categoryViewModel::downloadCategory,
                                onDeleteCategoryOffline = categoryViewModel::deleteCategoryOffline,
                                onCancelDownload = categoryViewModel::cancelDownload,
                                onFilterChange = categoryViewModel::setFilterText,
                                onRetry = { categoryViewModel.loadPoetRoot(poetId) }
                            )
                        }

                        composable(
                            route = Routes.CATEGORY,
                            arguments = listOf(
                                navArgument("catId") { type = NavType.IntType },
                                navArgument("poetId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val catId = backStackEntry.arguments?.getInt("catId") ?: 0
                            val poetId = backStackEntry.arguments?.getInt("poetId") ?: 0
                            val categoryViewModel: CategoryViewModel =
                                viewModel(factory = CategoryViewModel.factory(container))
                            val state by categoryViewModel.uiState.collectAsStateWithLifecycle()

                            LaunchedEffect(catId) {
                                categoryViewModel.loadCategory(catId, poetId.takeIf { it > 0 })
                            }

                            CategoryScreen(
                                uiState = state,
                                onBack = { navController.popBackStack() },
                                onHomeClick = {
                                    navController.popBackStack(Routes.HOME, inclusive = false)
                                },
                                onBreadcrumbClick = { targetCatId ->
                                    if (targetCatId != catId) {
                                        navController.navigate(Routes.category(targetCatId, poetId))
                                    }
                                },
                                onSubCategoryClick = { sub, pId ->
                                    navController.navigate(Routes.category(sub.id, pId ?: poetId))
                                },
                                onPoemClick = { poem -> navController.navigate(Routes.poem(poem.id)) },
                                onDownloadPoet = categoryViewModel::downloadFullPoet,
                                onDownloadCategory = categoryViewModel::downloadCategory,
                                onDeleteCategoryOffline = categoryViewModel::deleteCategoryOffline,
                                onCancelDownload = categoryViewModel::cancelDownload,
                                onFilterChange = categoryViewModel::setFilterText,
                                onRetry = { categoryViewModel.loadCategory(catId, poetId.takeIf { it > 0 }) }
                            )
                        }

                        composable(
                            route = Routes.POEM,
                            arguments = listOf(navArgument("poemId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val poemId = backStackEntry.arguments?.getInt("poemId") ?: 0
                            val poemViewModel: PoemViewModel =
                                viewModel(factory = PoemViewModel.factory(container))
                            val state by poemViewModel.uiState.collectAsStateWithLifecycle()

                            LaunchedEffect(poemId) {
                                poemViewModel.loadPoem(poemId)
                            }

                            PoemScreen(
                                uiState = state,
                                readerSettings = readerSettings,
                                onBack = { navController.popBackStack() },
                                onNavigatePoem = { targetId ->
                                    navController.navigate(Routes.poem(targetId)) {
                                        popUpTo(Routes.POEM) { inclusive = true }
                                    }
                                },
                                onToggleFavorite = poemViewModel::toggleFavorite,
                                onSaveNote = poemViewModel::savePersonalNote,
                                onPlayRecitation = poemViewModel::playRecitation,
                                onToggleAudioPlayPause = poemViewModel::toggleAudioPlayPause,
                                onSeekAudio = poemViewModel::seekAudioTo,
                                onStopAudio = poemViewModel::stopAudio,
                                onLoadSimilarPoems = poemViewModel::loadSimilarPoems,
                                onOpenAppearanceSettings = { showAppearanceDialog = true },
                                onRetry = { poemViewModel.loadPoem(poemId) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAppearanceDialog) {
        ReaderAppearanceDialog(
            settings = readerSettings,
            onDismiss = { showAppearanceDialog = false },
            onSelectTheme = mainViewModel::setReadingTheme,
            onFontSizeChange = mainViewModel::setPoemFontSize,
            onClassicSerifChange = mainViewModel::setClassicSerif,
            onSideBySideChange = mainViewModel::setSideBySideCouplets,
            onShowNumbersChange = mainViewModel::setShowCoupletNumbers
        )
    }

    if (showUpdateDialog) {
        AppUpdateDialog(
            updateState = updateState,
            githubRepo = readerSettings.githubRepo,
            autoCheckEnabled = readerSettings.autoCheckUpdates,
            onDismiss = { showUpdateDialog = false },
            onAutoCheckChange = mainViewModel::setAutoCheckUpdates,
            onCheckNow = mainViewModel::checkForUpdatesManual,
            onDownload = mainViewModel::startUpdateDownload,
            onCancelDownload = mainViewModel::cancelUpdateDownload,
            onInstall = mainViewModel::installDownloadedUpdate
        )
    }
}
