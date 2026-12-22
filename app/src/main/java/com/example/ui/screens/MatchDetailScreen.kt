package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Stadium
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FootballMatch
import com.example.model.MatchDetail
import com.example.model.MatchEvent
import com.example.model.MatchEventType
import com.example.model.MatchStatRow
import com.example.model.TeamRoster
import com.example.model.UiState
import com.example.ui.components.LivePulseDot
import com.example.ui.components.NetworkErrorState
import com.example.ui.components.StateMessageCard
import com.example.ui.components.TeamCrest
import com.example.ui.theme.BarlowCondensed
import com.example.ui.theme.FootDirectThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    match: FootballMatch,
    detailState: UiState<MatchDetail>,
    isRefreshing: Boolean,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.tab_summary),
        stringResource(R.string.tab_stats),
        stringResource(R.string.tab_lineups),
        stringResource(R.string.tab_info)
    )
    val tokens = FootDirectThemeTokens.colors
    val liveMatch = (detailState as? UiState.Success)?.data?.match ?: match

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Stadium Scoreboard Header
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_stadium_1797936030421),
                contentDescription = stringResource(R.string.cd_hero_stadium),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xCC070C10),
                                Color(0xB80A1118),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("match_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                    Text(
                        text = liveMatch.league.nameFr,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("match_detail_favorite")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isFavorite) {
                                stringResource(R.string.cd_favorite_remove)
                            } else {
                                stringResource(R.string.cd_favorite_add)
                            },
                            tint = if (isFavorite) tokens.cardYellow else Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            val scorePart = if (liveMatch.homeTeam.score != null && liveMatch.awayTeam.score != null) {
                                "${liveMatch.homeTeam.score} - ${liveMatch.awayTeam.score}"
                            } else {
                                "à ${liveMatch.kickoffTimeLabel}"
                            }
                            val shareText = "${liveMatch.homeTeam.name} $scorePart ${liveMatch.awayTeam.name} (${liveMatch.league.shortNameFr}) — ${liveMatch.statusDetailFr} sur FootDirect"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Partager le score"))
                        },
                        modifier = Modifier.testTag("match_detail_share")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.cd_share),
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TeamCrest(
                            name = liveMatch.homeTeam.name,
                            abbreviation = liveMatch.homeTeam.abbreviation,
                            logoUrl = liveMatch.homeTeam.logoUrl,
                            size = 56.dp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = liveMatch.homeTeam.shortName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(
                        modifier = Modifier.width(126.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (liveMatch.homeTeam.score != null && liveMatch.awayTeam.score != null) {
                            Text(
                                text = "${liveMatch.homeTeam.score} – ${liveMatch.awayTeam.score}",
                                style = MaterialTheme.typography.displayLarge,
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = liveMatch.kickoffTimeLabel,
                                style = MaterialTheme.typography.displayMedium,
                                color = Color(0xFF00E676)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (liveMatch.isLive) {
                                tokens.live.copy(alpha = 0.28f)
                            } else {
                                Color.White.copy(alpha = 0.16f)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (liveMatch.isLive) {
                                    LivePulseDot(color = tokens.live, size = 7.dp)
                                }
                                Text(
                                    text = if (liveMatch.isLive) {
                                        "${liveMatch.minuteDisplay} · EN DIRECT"
                                    } else {
                                        liveMatch.statusDetailFr.uppercase()
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (liveMatch.isLive) Color(0xFFFF7A91) else Color.White
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TeamCrest(
                            name = liveMatch.awayTeam.name,
                            abbreviation = liveMatch.awayTeam.abbreviation,
                            logoUrl = liveMatch.awayTeam.logoUrl,
                            size = 56.dp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = liveMatch.awayTeam.shortName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Sub-tabs
        SecondaryTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("match_tab_$index")
                )
            }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (detailState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                is UiState.Error -> {
                    NetworkErrorState(
                        subtitle = detailState.messageFr,
                        onRetry = onRefresh
                    )
                }

                is UiState.Success -> {
                    val detail = detailState.data
                    when (selectedTabIndex) {
                        0 -> MatchEventsTab(events = detail.events)
                        1 -> MatchStatsTab(stats = detail.stats, detail = detail)
                        2 -> MatchLineupsTab(detail.homeRoster, detail.awayRoster)
                        3 -> MatchInfoTab(detail = detail)
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchEventsTab(events: List<MatchEvent>) {
    if (events.isEmpty()) {
        StateMessageCard(
            title = "Aucun fait de jeu pour l'instant",
            subtitle = "Les buts, cartons et remplacements apparaîtront ici en temps réel.",
            icon = Icons.Outlined.Timeline
        )
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(events, key = { it.id }) { event ->
            EventTimelineCard(event = event)
        }
    }
}

@Composable
private fun EventTimelineCard(event: MatchEvent) {
    val tokens = FootDirectThemeTokens.colors
    val iconColor = when (event.type) {
        MatchEventType.GOAL, MatchEventType.PENALTY_GOAL -> MaterialTheme.colorScheme.primary
        MatchEventType.OWN_GOAL -> tokens.relegation
        MatchEventType.YELLOW_CARD -> tokens.cardYellow
        MatchEventType.RED_CARD -> tokens.relegation
        MatchEventType.SUBSTITUTION -> tokens.champions
        MatchEventType.VAR -> tokens.conference
        MatchEventType.OTHER -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val badgeLabel = when (event.type) {
        MatchEventType.GOAL -> "BUT"
        MatchEventType.PENALTY_GOAL -> "PEN."
        MatchEventType.OWN_GOAL -> "CSC"
        MatchEventType.YELLOW_CARD -> "JAUNE"
        MatchEventType.RED_CARD -> "ROUGE"
        MatchEventType.SUBSTITUTION -> "REMPL."
        MatchEventType.VAR -> "VAR"
        MatchEventType.OTHER -> "INFO"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (event.type == MatchEventType.GOAL || event.type == MatchEventType.PENALTY_GOAL) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                tokens.hairline
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = event.minute,
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(42.dp)
            )

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                when (event.type) {
                    MatchEventType.YELLOW_CARD, MatchEventType.RED_CARD -> {
                        Box(
                            modifier = Modifier
                                .width(11.dp)
                                .height(15.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(iconColor)
                        )
                    }
                    MatchEventType.SUBSTITUTION -> {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = badgeLabel,
                            tint = iconColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Default.SportsSoccer,
                            contentDescription = badgeLabel,
                            tint = iconColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.playerName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!event.secondaryText.isNullOrBlank()) {
                    Text(
                        text = event.secondaryText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = iconColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = iconColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                if (event.scoreAfter != null) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = event.scoreAfter,
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchStatsTab(stats: List<MatchStatRow>, detail: MatchDetail) {
    if (stats.isEmpty()) {
        StateMessageCard(
            title = "Statistiques indisponibles",
            subtitle = "Les statistiques détaillées s'afficheront dès le début de la rencontre.",
            icon = Icons.Outlined.BarChart
        )
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = detail.match.homeTeam.shortName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = detail.match.awayTeam.shortName,
                    style = MaterialTheme.typography.labelLarge,
                    color = FootDirectThemeTokens.colors.champions
                )
            }
        }
        items(stats, key = { it.labelFr }) { row ->
            StatComparisonRow(row = row)
        }
    }
}

@Composable
private fun StatComparisonRow(row: MatchStatRow) {
    val animatedFraction by animateFloatAsState(
        targetValue = row.homeFraction,
        animationSpec = tween(durationMillis = 450),
        label = "stat_bar"
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FootDirectThemeTokens.colors.hairline)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = row.homeValueDisplay,
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = row.labelFr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = row.awayValueDisplay,
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Box(
                    modifier = Modifier
                        .weight(animatedFraction.coerceAtLeast(0.02f))
                        .height(8.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Box(
                    modifier = Modifier
                        .weight((1f - animatedFraction).coerceAtLeast(0.02f))
                        .height(8.dp)
                        .background(FootDirectThemeTokens.colors.champions)
                )
            }
        }
    }
}

@Composable
private fun MatchLineupsTab(homeRoster: TeamRoster?, awayRoster: TeamRoster?) {
    if (homeRoster == null && awayRoster == null) {
        StateMessageCard(
            title = "Compositions non publiées",
            subtitle = "Les onze de départ sont généralement disponibles une heure avant le coup d'envoi.",
            icon = Icons.Outlined.Groups
        )
        return
    }
    var showHome by remember { mutableIntStateOf(0) }
    val activeRoster = if (showHome == 0) homeRoster ?: awayRoster else awayRoster ?: homeRoster

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOfNotNull(homeRoster, awayRoster).forEachIndexed { idx, roster ->
                val selected = showHome == idx
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else FootDirectThemeTokens.colors.hairline
                    ),
                    onClick = { showHome = idx },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = roster.teamName,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!roster.formation.isNullOrBlank()) {
                            Text(
                                text = roster.formation,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (activeRoster != null) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "TITULAIRES (${activeRoster.starters.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                items(activeRoster.starters, key = { "s_${it.id}_${it.name}" }) { player ->
                    PlayerRow(
                        jersey = player.jersey,
                        name = player.name,
                        positionFr = player.positionFr,
                        isCaptain = player.isCaptain
                    )
                }
                if (activeRoster.substitutes.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "REMPLAÇANTS (${activeRoster.substitutes.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    items(activeRoster.substitutes, key = { "b_${it.id}_${it.name}" }) { player ->
                        PlayerRow(
                            jersey = player.jersey,
                            name = player.name,
                            positionFr = player.positionFr,
                            isCaptain = player.isCaptain
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerRow(
    jersey: String,
    name: String,
    positionFr: String,
    isCaptain: Boolean
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FootDirectThemeTokens.colors.hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = jersey.ifBlank { "–" },
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (isCaptain) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = FootDirectThemeTokens.colors.cardYellowContainer
                ) {
                    Text(
                        text = "C",
                        style = MaterialTheme.typography.labelMedium,
                        color = FootDirectThemeTokens.colors.cardYellow,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
            if (positionFr.isNotBlank()) {
                Text(
                    text = positionFr,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MatchInfoTab(detail: MatchDetail) {
    val match = detail.match
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, FootDirectThemeTokens.colors.hairline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoRow(Icons.Outlined.Info, "Compétition", match.league.nameFr)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = FootDirectThemeTokens.colors.hairline)
                    InfoRow(Icons.Outlined.Stadium, "Stade", listOfNotNull(match.venue, match.city).joinToString(", ").ifBlank { "À confirmer" })
                    if (!detail.referee.isNullOrBlank()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = FootDirectThemeTokens.colors.hairline)
                        InfoRow(Icons.Outlined.Person, "Arbitre", detail.referee)
                    }
                    if (match.attendance != null && match.attendance > 0) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = FootDirectThemeTokens.colors.hairline)
                        InfoRow(Icons.Outlined.Groups, "Affluence", "${match.attendance} spectateurs")
                    }
                }
            }
        }

        if (detail.homeForm.isNotEmpty() || detail.awayForm.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FootDirectThemeTokens.colors.hairline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Forme récente",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (detail.homeForm.isNotEmpty()) {
                            FormRow(teamName = match.homeTeam.shortName, form = detail.homeForm)
                        }
                        if (detail.awayForm.isNotEmpty()) {
                            FormRow(teamName = match.awayTeam.shortName, form = detail.awayForm)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun FormRow(teamName: String, form: List<String>) {
    val tokens = FootDirectThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = teamName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            form.forEach { res ->
                val bg = when (res) {
                    "V" -> MaterialTheme.colorScheme.primary
                    "D" -> tokens.relegation
                    else -> Color(0xFF6B7C8C)
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(bg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = res,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}
