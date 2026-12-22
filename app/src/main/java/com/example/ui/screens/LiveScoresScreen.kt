package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LeaguesCatalog
import com.example.model.FavoriteClub
import com.example.model.FootballMatch
import com.example.model.LeagueInfo
import com.example.model.MatchState
import com.example.model.UiState
import com.example.ui.components.LiveCountBadge
import com.example.ui.components.LivePulseDot
import com.example.ui.components.MatchListSkeleton
import com.example.ui.components.NetworkErrorState
import com.example.ui.components.StateMessageCard
import com.example.ui.components.TeamCrest
import com.example.ui.theme.BarlowCondensed
import com.example.ui.theme.FootDirectThemeTokens
import com.example.util.DateOption
import com.example.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScoresScreen(
    uiState: MainUiState,
    favoriteMatchIds: Set<String>,
    favoriteClubs: List<FavoriteClub>,
    onSelectDate: (Int) -> Unit,
    onSelectFilter: (String) -> Unit,
    onToggleSearch: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenMatch: (FootballMatch) -> Unit,
    onToggleFavoriteMatch: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allMatches = (uiState.matchesState as? UiState.Success)?.data.orEmpty()
    val liveTotalCount = remember(allMatches) { allMatches.count { it.isLive } }
    val favoriteClubIds = remember(favoriteClubs) { favoriteClubs.map { it.id }.toSet() }

    val filteredMatches = remember(
        allMatches,
        uiState.selectedMatchFilter,
        uiState.searchQuery,
        favoriteMatchIds,
        favoriteClubIds
    ) {
        val q = uiState.searchQuery.trim().lowercase()
        allMatches.filter { match ->
            val matchesFilter = when (uiState.selectedMatchFilter) {
                "ALL" -> true
                "LIVE" -> match.isLive
                "FAVORITES" -> match.id in favoriteMatchIds ||
                    match.homeTeam.id in favoriteClubIds ||
                    match.awayTeam.id in favoriteClubIds
                else -> match.league.code == uiState.selectedMatchFilter
            }
            val matchesSearch = q.isEmpty() ||
                match.homeTeam.name.lowercase().contains(q) ||
                match.awayTeam.name.lowercase().contains(q) ||
                match.league.nameFr.lowercase().contains(q) ||
                match.league.shortNameFr.lowercase().contains(q)
            matchesFilter && matchesSearch
        }
    }

    val featuredMatch = remember(filteredMatches, uiState.selectedMatchFilter, uiState.searchQuery) {
        if (uiState.searchQuery.isNotBlank()) null
        else filteredMatches.firstOrNull { it.isLive && it.league.priority <= 2 }
            ?: filteredMatches.firstOrNull { it.isLive }
            ?: filteredMatches.firstOrNull { it.statusState == MatchState.SCHEDULED && it.league.priority <= 1 }
            ?: filteredMatches.firstOrNull()
    }

    val groupedMatches = remember(filteredMatches) {
        filteredMatches
            .groupBy { it.league }
            .entries
            .sortedBy { it.key.priority }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "FOOT",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "DIRECT",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                if (liveTotalCount > 0) {
                    Spacer(modifier = Modifier.width(10.dp))
                    LiveCountBadge(liveCount = liveTotalCount)
                }
            }

            IconButton(
                onClick = { onToggleSearch(!uiState.isSearchActive) },
                modifier = Modifier.testTag("search_toggle_button")
            ) {
                Icon(
                    imageVector = if (uiState.isSearchActive) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = if (uiState.isSearchActive) {
                        stringResource(R.string.cd_close_search)
                    } else {
                        stringResource(R.string.cd_search)
                    },
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("refresh_matches_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Animated search input
        AnimatedVisibility(visible = uiState.isSearchActive) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_matches_hint),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close_search))
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("match_search_input")
            )
        }

        // Date strip
        DateStripRow(
            dateOptions = uiState.dateOptions,
            selectedIndex = uiState.selectedDateIndex,
            onSelectDate = onSelectDate
        )

        // Filter chips
        MatchFilterChipsRow(
            selectedFilter = uiState.selectedMatchFilter,
            liveCount = liveTotalCount,
            onSelectFilter = onSelectFilter
        )

        // Main scrollable content with pull-to-refresh
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshingMatches,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (val state = uiState.matchesState) {
                is UiState.Loading -> {
                    MatchListSkeleton(modifier = Modifier.fillMaxSize())
                }

                is UiState.Error -> {
                    NetworkErrorState(
                        subtitle = state.messageFr,
                        onRetry = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                is UiState.Success -> {
                    if (filteredMatches.isEmpty()) {
                        val isLiveFilter = uiState.selectedMatchFilter == "LIVE"
                        StateMessageCard(
                            title = if (isLiveFilter) {
                                stringResource(R.string.empty_live_title)
                            } else {
                                stringResource(R.string.empty_matches_title)
                            },
                            subtitle = if (isLiveFilter) {
                                stringResource(R.string.empty_live_subtitle)
                            } else {
                                stringResource(R.string.empty_matches_subtitle)
                            },
                            icon = if (isLiveFilter) Icons.Outlined.LiveTv else Icons.Outlined.EventBusy,
                            actionLabel = if (uiState.selectedMatchFilter != "ALL") "Voir tous les matchs" else stringResource(R.string.retry),
                            onAction = {
                                if (uiState.selectedMatchFilter != "ALL") {
                                    onSelectFilter("ALL")
                                } else {
                                    onRefresh()
                                }
                            }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (featuredMatch != null) {
                                item(key = "hero_${featuredMatch.id}") {
                                    FeaturedMatchHeroCard(
                                        match = featuredMatch,
                                        isFavorite = featuredMatch.id in favoriteMatchIds,
                                        onClick = { onOpenMatch(featuredMatch) },
                                        onToggleFavorite = { onToggleFavoriteMatch(featuredMatch.id) }
                                    )
                                }
                            }

                            uiState.lastUpdatedLabel?.let { label ->
                                item(key = "updated_timestamp") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp, bottom = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${filteredMatches.size} rencontres",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            groupedMatches.forEach { (league, leagueMatches) ->
                                item(key = "header_${league.code}") {
                                    LeagueSectionHeader(
                                        league = league,
                                        matchCount = leagueMatches.size,
                                        liveCount = leagueMatches.count { it.isLive }
                                    )
                                }

                                item(key = "group_${league.code}") {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, FootDirectThemeTokens.colors.hairline)
                                    ) {
                                        Column {
                                            leagueMatches.forEachIndexed { idx, match ->
                                                MatchRowItem(
                                                    match = match,
                                                    isFavorite = match.id in favoriteMatchIds,
                                                    onClick = { onOpenMatch(match) },
                                                    onToggleFavorite = { onToggleFavoriteMatch(match.id) }
                                                )
                                                if (idx < leagueMatches.lastIndex) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 14.dp),
                                                        color = FootDirectThemeTokens.colors.hairline.copy(alpha = 0.6f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateStripRow(
    dateOptions: List<DateOption>,
    selectedIndex: Int,
    onSelectDate: (Int) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(dateOptions) { index, option ->
            val selected = index == selectedIndex
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = if (selected) null else BorderStroke(1.dp, FootDirectThemeTokens.colors.hairline),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectDate(index) }
                    .testTag("date_chip_${option.offsetDays}")
            ) {
                Column(
                    modifier = Modifier
                        .width(56.dp)
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = option.shortLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = option.dayNumber,
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchFilterChipsRow(
    selectedFilter: String,
    liveCount: Int,
    onSelectFilter: (String) -> Unit
) {
    val chips = remember(liveCount) {
        buildList {
            add("ALL" to "Tous")
            add("LIVE" to if (liveCount > 0) "En direct ($liveCount)" else "En direct")
            add("FAVORITES" to "Favoris")
            LeaguesCatalog.allLeagues.forEach { add(it.code to it.shortNameFr) }
        }
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(chips, key = { it.first }) { (key, label) ->
            val selected = selectedFilter == key
            val isLiveChip = key == "LIVE"
            val tokens = FootDirectThemeTokens.colors
            FilterChip(
                selected = selected,
                onClick = { onSelectFilter(key) },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isLiveChip && liveCount > 0) {
                            LivePulseDot(
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else tokens.live,
                                size = 7.dp
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = if (isLiveChip) tokens.live else MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = if (isLiveChip) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = tokens.hairline,
                    selectedBorderColor = if (isLiveChip) tokens.live else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("filter_chip_$key")
            )
        }
    }
}

@Composable
private fun FeaturedMatchHeroCard(
    match: FootballMatch,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val tokens = FootDirectThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0B1218),
        border = BorderStroke(
            width = 1.dp,
            color = if (match.isLive) tokens.live.copy(alpha = 0.6f) else Color(0xFF283846)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("featured_match_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_stadium_1797936030421),
                contentDescription = stringResource(R.string.cd_hero_stadium),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
            )
            // Deep broadcast scrim
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xD90A1016),
                                Color(0xBF0B131A),
                                Color(0xEE080D12)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(match.league.badgeColorHex))
                        )
                        Text(
                            text = "${stringResource(R.string.featured_match_label)} · ${match.league.shortNameFr.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFBFD0E0)
                        )
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("featured_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isFavorite) {
                                stringResource(R.string.cd_favorite_remove)
                            } else {
                                stringResource(R.string.cd_favorite_add)
                            },
                            tint = if (isFavorite) tokens.cardYellow else Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Home team
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TeamCrest(
                            name = match.homeTeam.name,
                            abbreviation = match.homeTeam.abbreviation,
                            logoUrl = match.homeTeam.logoUrl,
                            size = 44.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = match.homeTeam.shortName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Score / Clock center
                    Column(
                        modifier = Modifier.width(122.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (match.homeTeam.score != null && match.awayTeam.score != null) {
                            Text(
                                text = "${match.homeTeam.score} – ${match.awayTeam.score}",
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = match.kickoffTimeLabel,
                                style = MaterialTheme.typography.displayMedium,
                                color = Color(0xFF00E676)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (match.isLive) {
                                tokens.live.copy(alpha = 0.22f)
                            } else {
                                Color.White.copy(alpha = 0.14f)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (match.isLive) {
                                    LivePulseDot(color = tokens.live, size = 6.dp)
                                }
                                Text(
                                    text = if (match.isLive) {
                                        "${match.minuteDisplay} · DIRECT"
                                    } else {
                                        match.statusDetailFr.uppercase()
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (match.isLive) Color(0xFFFF6D86) else Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    // Away team
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TeamCrest(
                            name = match.awayTeam.name,
                            abbreviation = match.awayTeam.abbreviation,
                            logoUrl = match.awayTeam.logoUrl,
                            size = 44.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = match.awayTeam.shortName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val venueLine = listOfNotNull(match.venue, match.broadcast).joinToString(" · ")
                if (venueLine.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = venueLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA9BACB),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun LeagueSectionHeader(
    league: LeagueInfo,
    matchCount: Int,
    liveCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(league.badgeColorHex))
            )
            Text(
                text = league.nameFr,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = league.countryFr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (liveCount > 0) {
            LiveCountBadge(liveCount = liveCount)
        } else {
            Text(
                text = "$matchCount",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MatchRowItem(
    match: FootballMatch,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = FootDirectThemeTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 2.dp, top = 10.dp, bottom = 10.dp)
            .testTag("match_row_${match.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Minute / Kickoff column
        Column(
            modifier = Modifier.width(52.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (match.isLive) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LivePulseDot(color = tokens.live, size = 6.dp)
                    Text(
                        text = match.minuteDisplay,
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = tokens.live,
                        maxLines = 1
                    )
                }
            } else {
                Text(
                    text = match.minuteDisplay,
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = when (match.statusState) {
                        MatchState.FINISHED -> MaterialTheme.colorScheme.onSurfaceVariant
                        MatchState.POSTPONED -> tokens.relegation
                        else -> MaterialTheme.colorScheme.onBackground
                    },
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Vertical accent bar
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(42.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(
                    if (match.isLive) tokens.live else tokens.hairline
                )
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Teams + scores
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TeamScoreLine(
                name = match.homeTeam.shortName,
                fullName = match.homeTeam.name,
                abbr = match.homeTeam.abbreviation,
                logoUrl = match.homeTeam.logoUrl,
                score = match.homeTeam.score,
                isWinner = match.homeTeam.isWinner,
                isLive = match.isLive,
                isFinished = match.statusState == MatchState.FINISHED
            )
            TeamScoreLine(
                name = match.awayTeam.shortName,
                fullName = match.awayTeam.name,
                abbr = match.awayTeam.abbreviation,
                logoUrl = match.awayTeam.logoUrl,
                score = match.awayTeam.score,
                isWinner = match.awayTeam.isWinner,
                isLive = match.isLive,
                isFinished = match.statusState == MatchState.FINISHED
            )
        }

        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.testTag("fav_match_${match.id}")
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = if (isFavorite) {
                    stringResource(R.string.cd_favorite_remove)
                } else {
                    stringResource(R.string.cd_favorite_add)
                },
                tint = if (isFavorite) tokens.cardYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun TeamScoreLine(
    name: String,
    fullName: String,
    abbr: String,
    logoUrl: String?,
    score: String?,
    isWinner: Boolean,
    isLive: Boolean,
    isFinished: Boolean
) {
    val nameColor = when {
        isFinished && !isWinner -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TeamCrest(
            name = fullName,
            abbreviation = abbr,
            logoUrl = logoUrl,
            size = 22.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isWinner || isLive) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = nameColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (score != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = score,
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = when {
                    isLive -> FootDirectThemeTokens.colors.live
                    isWinner -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier
                    .width(24.dp)
                    .then(
                        if (isLive) Modifier.border(0.dp, Color.Transparent) else Modifier
                    ),
                textAlign = TextAlign.End
            )
        }
    }
}
