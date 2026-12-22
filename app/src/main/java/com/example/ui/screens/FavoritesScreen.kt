package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LeaguesCatalog
import com.example.model.FavoriteClub
import com.example.model.FootballMatch
import com.example.ui.components.TeamCrest
import com.example.ui.theme.BarlowCondensed
import com.example.ui.theme.FootDirectThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoritesScreen(
    allMatches: List<FootballMatch>,
    favoriteMatchIds: Set<String>,
    favoriteClubs: List<FavoriteClub>,
    onOpenMatch: (FootballMatch) -> Unit,
    onToggleFavoriteMatch: (String) -> Unit,
    onToggleFavoriteClub: (FavoriteClub) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteClubIds = remember(favoriteClubs) { favoriteClubs.map { it.id }.toSet() }
    val trackedMatches = remember(allMatches, favoriteMatchIds, favoriteClubIds) {
        allMatches.filter {
            it.id in favoriteMatchIds ||
                it.homeTeam.id in favoriteClubIds ||
                it.awayTeam.id in favoriteClubIds
        }
    }
    val tokens = FootDirectThemeTokens.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = "FAVORIS",
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                letterSpacing = 0.5.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Suivez vos clubs et vos rencontres prioritaires",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (favoriteClubs.isEmpty() && favoriteMatchIds.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.hairline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_favorites_1797936030966),
                                contentDescription = stringResource(R.string.cd_empty_favorites),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(136.dp)
                                    .clip(RoundedCornerShape(20.dp))
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.empty_favorites_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.empty_favorites_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (trackedMatches.isNotEmpty()) {
                item {
                    Text(
                        text = "MATCHS SUIVIS (${trackedMatches.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.hairline)
                    ) {
                        Column {
                            trackedMatches.forEachIndexed { idx, match ->
                                MatchRowItem(
                                    match = match,
                                    isFavorite = match.id in favoriteMatchIds,
                                    onClick = { onOpenMatch(match) },
                                    onToggleFavorite = { onToggleFavoriteMatch(match.id) }
                                )
                                if (idx < trackedMatches.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        color = tokens.hairline.copy(alpha = 0.55f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (favoriteClubs.isNotEmpty()) {
                item {
                    Text(
                        text = "MES CLUBS (${favoriteClubs.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.hairline)
                    ) {
                        Column {
                            favoriteClubs.forEachIndexed { idx, club ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TeamCrest(
                                        name = club.name,
                                        abbreviation = club.shortName.take(3).uppercase(),
                                        logoUrl = club.logoUrl,
                                        size = 30.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = club.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = LeaguesCatalog.byCode(club.leagueCode)?.shortNameFr ?: "Football",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleFavoriteClub(club) },
                                        modifier = Modifier.testTag("remove_club_${club.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = stringResource(R.string.cd_favorite_remove),
                                            tint = tokens.cardYellow
                                        )
                                    }
                                }
                                if (idx < favoriteClubs.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        color = tokens.hairline.copy(alpha = 0.55f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "CLUBS POPULAIRES",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LeaguesCatalog.suggestedClubs.forEach { club ->
                        val isFollowed = club.id in favoriteClubIds
                        FilterChip(
                            selected = isFollowed,
                            onClick = { onToggleFavoriteClub(club) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isFollowed) Icons.Default.Check else Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = club.shortName,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isFollowed,
                                borderColor = tokens.hairline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("suggested_club_${club.id}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
