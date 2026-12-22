package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.StarBorder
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
import com.example.model.AppTab
import com.example.model.ThemeMode
import com.example.model.UiState
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.LiveScoresScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.SettingsBottomSheet
import com.example.ui.screens.StandingsScreen
import com.example.ui.theme.FootDirectTheme
import com.example.ui.theme.FootDirectThemeTokens
import com.example.viewmodel.FootDirectViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: FootDirectViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            FootDirectTheme(darkTheme = darkTheme) {
                FootDirectApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavItemSpec(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItemSpec(AppTab.LIVE, R.string.nav_live, Icons.Filled.SportsSoccer, Icons.Outlined.SportsSoccer, "nav_tab_live"),
    NavItemSpec(AppTab.NEWS, R.string.nav_news, Icons.Filled.Newspaper, Icons.Outlined.Newspaper, "nav_tab_news"),
    NavItemSpec(AppTab.STANDINGS, R.string.nav_standings, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_tab_standings"),
    NavItemSpec(AppTab.FAVORITES, R.string.nav_favorites, Icons.Filled.Star, Icons.Outlined.StarBorder, "nav_tab_favorites")
)

@Composable
private fun FootDirectApp(viewModel: FootDirectViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteMatchIds by viewModel.favoriteMatchIds.collectAsStateWithLifecycle()
    val favoriteClubs by viewModel.favoriteClubs.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val autoRefreshEnabled by viewModel.autoRefreshEnabled.collectAsStateWithLifecycle()

    val selectedMatch = uiState.selectedMatch
    val selectedArticle = uiState.selectedArticle

    AnimatedContent(
        targetState = Triple(selectedMatch != null, selectedArticle != null, uiState.activeTab),
        transitionSpec = {
            if (targetState.first || targetState.second) {
                (slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(200)))
                    .togetherWith(fadeOut(tween(150)))
            } else {
                fadeIn(tween(180)).togetherWith(slideOutHorizontally(tween(200)) { it / 4 } + fadeOut(tween(150)))
            }
        },
        label = "screen_transition"
    ) { (hasMatch, hasArticle, activeTab) ->
        when {
            hasMatch && selectedMatch != null -> {
                MatchDetailScreen(
                    match = selectedMatch,
                    detailState = uiState.matchDetailState,
                    isRefreshing = uiState.isRefreshingDetail,
                    isFavorite = selectedMatch.id in favoriteMatchIds,
                    onBack = viewModel::closeMatchDetail,
                    onRefresh = { viewModel.refreshSelectedMatchDetail(silent = false) },
                    onToggleFavorite = { viewModel.toggleFavoriteMatch(selectedMatch.id) },
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                )
            }
            hasArticle && selectedArticle != null -> {
                ArticleDetailScreen(
                    article = selectedArticle,
                    onBack = viewModel::closeArticle,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                )
            }
            else -> {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    val isExpanded = maxWidth >= 840.dp
                    val content: @Composable (Modifier) -> Unit = { contentModifier ->
                        Box(
                            modifier = contentModifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .widthIn(max = 760.dp)
                            ) {
                                when (activeTab) {
                                    AppTab.LIVE -> LiveScoresScreen(
                                        uiState = uiState,
                                        favoriteMatchIds = favoriteMatchIds,
                                        favoriteClubs = favoriteClubs,
                                        onSelectDate = viewModel::selectDate,
                                        onSelectFilter = viewModel::selectMatchFilter,
                                        onToggleSearch = viewModel::toggleSearch,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onRefresh = { viewModel.loadMatches(showLoading = false, isUserPull = true) },
                                        onOpenMatch = viewModel::openMatchDetail,
                                        onToggleFavoriteMatch = viewModel::toggleFavoriteMatch,
                                        onOpenSettings = { viewModel.setSettingsSheetVisible(true) }
                                    )
                                    AppTab.NEWS -> NewsScreen(
                                        newsState = uiState.newsState,
                                        isRefreshing = uiState.isRefreshingNews,
                                        selectedFilter = uiState.selectedNewsFilter,
                                        onSelectFilter = viewModel::selectNewsFilter,
                                        onRefresh = { viewModel.loadNews(showLoading = false, isUserPull = true) },
                                        onOpenArticle = viewModel::openArticle
                                    )
                                    AppTab.STANDINGS -> StandingsScreen(
                                        selectedLeague = uiState.selectedStandingsLeague,
                                        standingsState = uiState.standingsState,
                                        favoriteClubs = favoriteClubs,
                                        onSelectLeague = viewModel::selectStandingsLeague,
                                        onRefresh = {
                                            viewModel.loadStandings(uiState.selectedStandingsLeague, forceRefresh = true)
                                        },
                                        onToggleFavoriteClub = viewModel::toggleFavoriteClub
                                    )
                                    AppTab.FAVORITES -> FavoritesScreen(
                                        allMatches = (uiState.matchesState as? UiState.Success)?.data.orEmpty(),
                                        favoriteMatchIds = favoriteMatchIds,
                                        favoriteClubs = favoriteClubs,
                                        onOpenMatch = viewModel::openMatchDetail,
                                        onToggleFavoriteMatch = viewModel::toggleFavoriteMatch,
                                        onToggleFavoriteClub = viewModel::toggleFavoriteClub
                                    )
                                }
                            }
                        }
                    }

                    if (isExpanded) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                navItems.forEach { spec ->
                                    val selected = activeTab == spec.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(spec.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                                                contentDescription = stringResource(spec.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(spec.labelRes),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(spec.testTag)
                                    )
                                }
                            }
                            content(Modifier.weight(1f))
                        }
                    } else {
                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    navItems.forEach { spec ->
                                        val selected = activeTab == spec.tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(spec.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                                                    contentDescription = stringResource(spec.labelRes)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = stringResource(spec.labelRes),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag(spec.testTag)
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            content(Modifier.padding(innerPadding))
                        }
                    }
                }
            }
        }
    }

    if (uiState.showSettingsSheet) {
        SettingsBottomSheet(
            themeMode = themeMode,
            autoRefreshEnabled = autoRefreshEnabled,
            onThemeModeChange = viewModel::setThemeMode,
            onAutoRefreshChange = viewModel::setAutoRefresh,
            onDismiss = { viewModel.setSettingsSheetVisible(false) }
        )
    }
}
