package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LeaguesCatalog
import com.example.model.FavoriteClub
import com.example.model.LeagueInfo
import com.example.model.LeagueStandings
import com.example.model.StandingRow
import com.example.model.UiState
import com.example.ui.components.NetworkErrorState
import com.example.ui.components.TeamCrest
import com.example.ui.theme.BarlowCondensed
import com.example.ui.theme.FootDirectThemeTokens

@Composable
fun StandingsScreen(
    selectedLeague: LeagueInfo,
    standingsState: UiState<LeagueStandings>,
    favoriteClubs: List<FavoriteClub>,
    onSelectLeague: (LeagueInfo) -> Unit,
    onRefresh: () -> Unit,
    onToggleFavoriteClub: (FavoriteClub) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteIds = remember(favoriteClubs) { favoriteClubs.map { it.id }.toSet() }
    val tokens = FootDirectThemeTokens.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CLASSEMENTS",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Touchez un club pour l'ajouter aux favoris",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("refresh_standings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LeaguesCatalog.standingsLeagues, key = { it.code }) { league ->
                val selected = league.code == selectedLeague.code
                FilterChip(
                    selected = selected,
                    onClick = { onSelectLeague(league) },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(league.badgeColorHex))
                            )
                            Text(text = league.shortNameFr, style = MaterialTheme.typography.labelLarge)
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = tokens.hairline,
                        selectedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("standings_league_${league.code}")
                )
            }
        }

        when (standingsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is UiState.Error -> {
                NetworkErrorState(
                    subtitle = standingsState.messageFr,
                    onRetry = onRefresh,
                    modifier = Modifier.fillMaxSize()
                )
            }
            is UiState.Success -> {
                val standings = standingsState.data
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, tokens.hairline)
                        ) {
                            Column {
                                // League title row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = standings.league.nameFr,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = standings.seasonLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // Table column headers
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceContainer)
                                        .padding(start = 10.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.standings_pos),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(28.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = stringResource(R.string.standings_team),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TableHeaderCell(stringResource(R.string.standings_played), 28.dp)
                                    TableHeaderCell(stringResource(R.string.standings_won), 26.dp)
                                    TableHeaderCell(stringResource(R.string.standings_draw), 26.dp)
                                    TableHeaderCell(stringResource(R.string.standings_lost), 26.dp)
                                    TableHeaderCell(stringResource(R.string.standings_diff), 36.dp)
                                    TableHeaderCell(stringResource(R.string.standings_pts), 34.dp, bold = true)
                                }

                                standings.rows.forEachIndexed { idx, row ->
                                    val zoneColor = when {
                                        row.rank <= standings.league.championsSpots -> tokens.champions
                                        row.rank <= standings.league.europaSpots -> tokens.europa
                                        standings.league.conferenceSpots > 0 && row.rank <= standings.league.conferenceSpots -> tokens.conference
                                        row.rank >= standings.league.relegationStartRank -> tokens.relegation
                                        else -> Color.Transparent
                                    }
                                    StandingRowItem(
                                        row = row,
                                        zoneColor = zoneColor,
                                        isFavorite = row.teamId in favoriteIds,
                                        onClick = {
                                            onToggleFavoriteClub(
                                                FavoriteClub(
                                                    id = row.teamId,
                                                    name = row.teamName,
                                                    shortName = row.teamName,
                                                    logoUrl = row.logoUrl,
                                                    leagueCode = standings.league.code
                                                )
                                            )
                                        }
                                    )
                                    if (idx < standings.rows.lastIndex) {
                                        HorizontalDivider(
                                            color = tokens.hairline.copy(alpha = 0.55f),
                                            modifier = Modifier.padding(horizontal = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        StandingsLegend(league = standings.league)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TableHeaderCell(label: String, widthDp: androidx.compose.ui.unit.Dp, bold: Boolean = false) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold
        ),
        color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.width(widthDp),
        textAlign = TextAlign.Center
    )
}

@Composable
private fun StandingRowItem(
    row: StandingRow,
    zoneColor: Color,
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isFavorite) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(end = 12.dp, top = 10.dp, bottom = 10.dp)
            .testTag("standing_row_${row.teamId}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left qualification bar
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                .background(zoneColor)
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = "${row.rank}",
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(24.dp),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.width(4.dp))
        TeamCrest(
            name = row.teamName,
            abbreviation = row.abbreviation,
            logoUrl = row.logoUrl,
            size = 20.dp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = row.teamName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isFavorite) FontWeight.Bold else FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = FootDirectThemeTokens.colors.cardYellow,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
        TableNumCell("${row.played}", 28.dp)
        TableNumCell("${row.won}", 26.dp)
        TableNumCell("${row.drawn}", 26.dp)
        TableNumCell("${row.lost}", 26.dp)
        val diffStr = if (row.goalDiff > 0) "+${row.goalDiff}" else "${row.goalDiff}"
        TableNumCell(
            diffStr,
            36.dp,
            color = when {
                row.goalDiff > 0 -> MaterialTheme.colorScheme.primary
                row.goalDiff < 0 -> FootDirectThemeTokens.colors.relegation
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        Text(
            text = "${row.points}",
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(34.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TableNumCell(
    value: String,
    widthDp: androidx.compose.ui.unit.Dp,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Text(
        text = value,
        fontFamily = BarlowCondensed,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = color,
        modifier = Modifier.width(widthDp),
        textAlign = TextAlign.Center
    )
}

@Composable
private fun StandingsLegend(league: LeagueInfo) {
    val tokens = FootDirectThemeTokens.colors
    Column(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendItem(tokens.champions, stringResource(R.string.zone_champions))
            LegendItem(tokens.europa, stringResource(R.string.zone_europa))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            if (league.conferenceSpots > 0) {
                LegendItem(tokens.conference, stringResource(R.string.zone_conference))
            }
            LegendItem(tokens.relegation, stringResource(R.string.zone_relegation))
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
