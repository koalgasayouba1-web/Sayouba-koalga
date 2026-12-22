package com.example.data

import com.example.model.FootballMatch
import com.example.model.LeagueInfo
import com.example.model.LeagueStandings
import com.example.model.MatchDetail
import com.example.model.MatchEvent
import com.example.model.MatchEventType
import com.example.model.MatchStatRow
import com.example.model.MatchState
import com.example.model.NewsArticle
import com.example.model.PlayerLineup
import com.example.model.StandingRow
import com.example.model.TeamInfo
import com.example.model.TeamRoster
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class FootballRepository {
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "FootDirectAndroid/1.0")
                .build()
            chain.proceed(request)
        }
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val espnApi: EspnApiService = Retrofit.Builder()
        .baseUrl("https://site.api.espn.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(EspnApiService::class.java)

    private data class RssSource(val name: String, val url: String, val defaultCategory: String)

    private val rssSources = listOf(
        RssSource("RMC Sport", "https://rmcsport.bfmtv.com/rss/football/", "Actualité"),
        RssSource("Foot Mercato", "https://www.footmercato.net/flux-rss", "Mercato"),
        RssSource("RMC Mercato", "https://rmcsport.bfmtv.com/rss/football/transferts/", "Mercato"),
        RssSource("L'Équipe", "https://dwh.lequipe.fr/api/edito/rss?path=/Football/", "Actualité"),
    )

    suspend fun fetchMatchesForDate(dateParamYyyyMmDd: String): Result<List<FootballMatch>> =
        withContext(Dispatchers.IO) {
            runCatching {
                var successCount = 0
                val matches = coroutineScope {
                    LeaguesCatalog.allLeagues.map { league ->
                        async {
                            runCatching {
                                val response = espnApi.getScoreboard(
                                    league = league.code,
                                    dates = dateParamYyyyMmDd
                                )
                                successCount++
                                response.events.orEmpty().mapNotNull { mapEvent(it, league) }
                            }.getOrDefault(emptyList())
                        }
                    }.awaitAll().flatten()
                }
                if (successCount == 0 && matches.isEmpty()) {
                    throw IOException("Impossible de contacter le serveur des scores.")
                }
                matches.sortedWith(
                    compareBy<FootballMatch> { if (it.isLive) 0 else 1 }
                        .thenBy { it.league.priority }
                        .thenBy { it.kickoffMillis }
                )
            }
        }

    suspend fun fetchMatchDetail(fallbackMatch: FootballMatch): Result<MatchDetail> =
        withContext(Dispatchers.IO) {
            runCatching {
                val summary = espnApi.getMatchSummary(
                    league = fallbackMatch.league.code,
                    eventId = fallbackMatch.id
                )
                val comp = summary.header?.competitions?.firstOrNull()
                val homeCompetitor = comp?.competitors?.firstOrNull { it.homeAway == "home" }
                    ?: comp?.competitors?.firstOrNull()
                val awayCompetitor = comp?.competitors?.firstOrNull { it.homeAway == "away" }
                    ?: comp?.competitors?.getOrNull(1)

                val homeId = homeCompetitor?.team?.id ?: fallbackMatch.homeTeam.id
                val statusState = parseMatchState(comp?.status) ?: fallbackMatch.statusState
                val updatedMatch = fallbackMatch.copy(
                    statusState = statusState,
                    minuteDisplay = formatMinuteDisplay(comp?.status, statusState, fallbackMatch.kickoffTimeLabel),
                    statusDetailFr = formatStatusDetailFr(comp?.status, statusState),
                    homeTeam = fallbackMatch.homeTeam.copy(
                        score = homeCompetitor?.score ?: fallbackMatch.homeTeam.score,
                        isWinner = homeCompetitor?.winner ?: fallbackMatch.homeTeam.isWinner
                    ),
                    awayTeam = fallbackMatch.awayTeam.copy(
                        score = awayCompetitor?.score ?: fallbackMatch.awayTeam.score,
                        isWinner = awayCompetitor?.winner ?: fallbackMatch.awayTeam.isWinner
                    ),
                    venue = summary.gameInfo?.venue?.fullName ?: fallbackMatch.venue,
                    city = summary.gameInfo?.venue?.address?.city ?: fallbackMatch.city,
                    attendance = summary.gameInfo?.attendance ?: comp?.attendance ?: fallbackMatch.attendance
                )

                val events = summary.keyEvents.orEmpty().mapNotNull { ev ->
                    val typeText = ev.type?.text.orEmpty()
                    val evType = mapEventType(typeText, ev.scoringPlay == true)
                    val isHome = ev.team?.id == homeId
                    val player = ev.participants?.firstOrNull()?.athlete?.displayName
                        ?: ev.shortText
                        ?: ev.text
                        ?: return@mapNotNull null
                    val secondary = ev.participants?.getOrNull(1)?.athlete?.displayName
                        ?.let { name ->
                            if (evType == MatchEventType.SUBSTITUTION) "Remplace $name" else "Passe : $name"
                        }
                        ?: ev.text?.takeIf { it != player && evType == MatchEventType.VAR }
                    val scoreAfter = if (ev.scoringPlay == true && ev.homeScore != null && ev.awayScore != null) {
                        "${ev.homeScore} - ${ev.awayScore}"
                    } else null
                    MatchEvent(
                        id = ev.id ?: "${ev.clock?.displayValue}_$player",
                        minute = ev.clock?.displayValue?.takeIf { it.isNotBlank() } ?: "—",
                        type = evType,
                        isHomeTeam = isHome,
                        playerName = cleanEventPlayerName(player, typeText),
                        secondaryText = secondary,
                        scoreAfter = scoreAfter
                    )
                }.reversed()

                val stats = mapBoxscoreStats(summary.boxscore, homeId)

                val homeRoster = summary.rosters?.firstOrNull { it.homeAway == "home" }?.let { mapRoster(it) }
                val awayRoster = summary.rosters?.firstOrNull { it.homeAway == "away" }?.let { mapRoster(it) }

                val referee = summary.gameInfo?.officials?.firstOrNull()?.displayName
                    ?: summary.gameInfo?.officials?.firstOrNull()?.fullName

                MatchDetail(
                    match = updatedMatch,
                    events = events,
                    stats = stats,
                    homeRoster = homeRoster,
                    awayRoster = awayRoster,
                    referee = referee,
                    stadiumCapacity = summary.gameInfo?.venue?.capacity,
                    homeForm = parseFormList(homeCompetitor?.form),
                    awayForm = parseFormList(awayCompetitor?.form)
                )
            }
        }

    suspend fun fetchStandings(league: LeagueInfo): Result<LeagueStandings> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = espnApi.getStandings(league.code)
                val firstChild = response.children?.firstOrNull()
                    ?: throw IOException("Classement indisponible pour cette compétition.")
                val entries = firstChild.standings?.entries.orEmpty()
                if (entries.isEmpty()) {
                    throw IOException("Aucune équipe classée pour cette compétition.")
                }

                val rows = entries.mapIndexed { index, entry ->
                    val statsMap = entry.stats.orEmpty().associateBy { it.name.orEmpty() }
                    val rank = statsMap["rank"]?.value?.toInt() ?: (index + 1)
                    val played = statsMap["gamesPlayed"]?.value?.toInt() ?: 0
                    val won = statsMap["wins"]?.value?.toInt() ?: 0
                    val drawn = statsMap["ties"]?.value?.toInt() ?: 0
                    val lost = statsMap["losses"]?.value?.toInt() ?: 0
                    val gf = statsMap["pointsFor"]?.value?.toInt() ?: statsMap["goalsFor"]?.value?.toInt() ?: 0
                    val ga = statsMap["pointsAgainst"]?.value?.toInt() ?: statsMap["goalsAgainst"]?.value?.toInt() ?: 0
                    val gd = statsMap["pointDifferential"]?.value?.toInt() ?: (gf - ga)
                    val pts = statsMap["points"]?.value?.toInt() ?: (won * 3 + drawn)

                    StandingRow(
                        rank = rank,
                        teamId = entry.team?.id ?: "$index",
                        teamName = entry.team?.shortDisplayName ?: entry.team?.displayName ?: "Équipe",
                        abbreviation = entry.team?.abbreviation ?: "",
                        logoUrl = entry.team?.logos?.firstOrNull()?.href ?: entry.team?.logo,
                        played = played,
                        won = won,
                        drawn = drawn,
                        lost = lost,
                        goalsFor = gf,
                        goalsAgainst = ga,
                        goalDiff = gd,
                        points = pts,
                        note = entry.note?.description
                    )
                }.sortedBy { it.rank }

                val seasonLabel = firstChild.standings?.seasonDisplayName
                    ?: response.seasons?.firstOrNull()?.displayName
                    ?: "Saison en cours"

                LeagueStandings(
                    league = league,
                    seasonLabel = seasonLabel,
                    rows = rows
                )
            }
        }

    suspend fun fetchNews(): Result<List<NewsArticle>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val rssArticles = coroutineScope {
                    rssSources.map { src ->
                        async {
                            runCatching {
                                val req = Request.Builder().url(src.url).build()
                                okHttpClient.newCall(req).execute().use { resp ->
                                    if (!resp.isSuccessful) return@use emptyList()
                                    val body = resp.body?.string().orEmpty()
                                    if (body.isBlank()) return@use emptyList()
                                    RssNewsParser.parse(body, src.name, src.defaultCategory)
                                }
                            }.getOrDefault(emptyList())
                        }
                    }.awaitAll().flatten()
                }

                val merged = if (rssArticles.isNotEmpty()) {
                    rssArticles
                } else {
                    // Fallback to ESPN soccer news JSON if French RSS feeds are unreachable
                    coroutineScope {
                        listOf(LeaguesCatalog.LIGUE_1, LeaguesCatalog.CHAMPIONS_LEAGUE).map { league ->
                            async {
                                runCatching {
                                    espnApi.getNews(league.code, limit = 15).articles.orEmpty().mapNotNull { art ->
                                        val title = art.headline?.trim() ?: return@mapNotNull null
                                        val url = art.links?.web?.href ?: return@mapNotNull null
                                        NewsArticle(
                                            id = "espn_${art.id ?: url.hashCode()}",
                                            title = title,
                                            summary = art.description?.trim().orEmpty().ifBlank { title },
                                            source = "ESPN Foot",
                                            category = league.shortNameFr,
                                            publishedAtMillis = parseIsoMillis(art.published),
                                            imageUrl = art.images?.firstOrNull()?.url,
                                            articleUrl = url
                                        )
                                    }
                                }.getOrDefault(emptyList())
                            }
                        }.awaitAll().flatten()
                    }
                }

                if (merged.isEmpty()) {
                    throw IOException("Impossible de charger les actualités football.")
                }

                merged
                    .distinctBy { it.title.lowercase(Locale.FRANCE).take(48) }
                    .sortedByDescending { it.publishedAtMillis }
                    .take(60)
            }
        }

    private fun mapEvent(event: EspnEventDto, league: LeagueInfo): FootballMatch? {
        val id = event.id ?: return null
        val comp = event.competitions?.firstOrNull() ?: return null
        val competitors = comp.competitors.orEmpty()
        if (competitors.size < 2) return null

        val homeDto = competitors.firstOrNull { it.homeAway == "home" } ?: competitors[0]
        val awayDto = competitors.firstOrNull { it.homeAway == "away" } ?: competitors[1]

        val kickoffMillis = parseIsoMillis(comp.date ?: event.date)
        val timeLabel = formatLocalTime(kickoffMillis)
        val state = parseMatchState(comp.status) ?: MatchState.SCHEDULED
        val showScore = state != MatchState.SCHEDULED && state != MatchState.POSTPONED

        return FootballMatch(
            id = id,
            league = league,
            kickoffMillis = kickoffMillis,
            kickoffTimeLabel = timeLabel,
            statusState = state,
            minuteDisplay = formatMinuteDisplay(comp.status, state, timeLabel),
            statusDetailFr = formatStatusDetailFr(comp.status, state),
            homeTeam = TeamInfo(
                id = homeDto.team?.id ?: homeDto.id ?: "h_$id",
                name = homeDto.team?.displayName ?: homeDto.team?.name ?: "Domicile",
                shortName = homeDto.team?.shortDisplayName ?: homeDto.team?.name ?: "Dom.",
                abbreviation = homeDto.team?.abbreviation ?: "",
                logoUrl = homeDto.team?.logo ?: homeDto.team?.logos?.firstOrNull()?.href,
                score = if (showScore) homeDto.score ?: "0" else null,
                isHome = true,
                isWinner = homeDto.winner == true
            ),
            awayTeam = TeamInfo(
                id = awayDto.team?.id ?: awayDto.id ?: "a_$id",
                name = awayDto.team?.displayName ?: awayDto.team?.name ?: "Extérieur",
                shortName = awayDto.team?.shortDisplayName ?: awayDto.team?.name ?: "Ext.",
                abbreviation = awayDto.team?.abbreviation ?: "",
                logoUrl = awayDto.team?.logo ?: awayDto.team?.logos?.firstOrNull()?.href,
                score = if (showScore) awayDto.score ?: "0" else null,
                isHome = false,
                isWinner = awayDto.winner == true
            ),
            venue = comp.venue?.fullName,
            city = comp.venue?.address?.city,
            broadcast = comp.broadcasts?.firstOrNull()?.names?.firstOrNull(),
            attendance = comp.attendance
        )
    }

    private fun parseMatchState(status: EspnStatusDto?): MatchState? {
        val type = status?.type ?: return null
        val stateStr = type.state?.lowercase(Locale.ROOT)
        val nameStr = type.name?.uppercase(Locale.ROOT).orEmpty()
        return when {
            nameStr.contains("POSTPONED") || nameStr.contains("CANCELED") || nameStr.contains("SUSPENDED") -> MatchState.POSTPONED
            nameStr.contains("HALFTIME") || nameStr.contains("HALF_TIME") -> MatchState.HALFTIME
            stateStr == "in" -> MatchState.LIVE
            stateStr == "post" || type.completed == true -> MatchState.FINISHED
            stateStr == "pre" -> MatchState.SCHEDULED
            else -> MatchState.SCHEDULED
        }
    }

    private fun formatMinuteDisplay(status: EspnStatusDto?, state: MatchState, timeLabel: String): String {
        return when (state) {
            MatchState.LIVE -> status?.displayClock?.takeIf { it.isNotBlank() } ?: "LIVE"
            MatchState.HALFTIME -> "MT"
            MatchState.FINISHED -> "FIN"
            MatchState.POSTPONED -> "REP."
            MatchState.SCHEDULED -> timeLabel
        }
    }

    private fun formatStatusDetailFr(status: EspnStatusDto?, state: MatchState): String {
        val period = status?.period ?: 0
        val nameStr = status?.type?.name?.uppercase(Locale.ROOT).orEmpty()
        return when (state) {
            MatchState.LIVE -> when {
                nameStr.contains("PENALTY") || nameStr.contains("SHOOTOUT") -> "Tirs au but"
                nameStr.contains("EXTRA") || period >= 3 -> "Prolongation"
                period == 1 -> "1re mi-temps"
                period == 2 -> "2e mi-temps"
                else -> "En direct"
            }
            MatchState.HALFTIME -> "Mi-temps"
            MatchState.FINISHED -> when {
                nameStr.contains("PENALTY") -> "Terminé (TAB)"
                nameStr.contains("EXTRA") -> "Terminé (a.p.)"
                else -> "Terminé"
            }
            MatchState.POSTPONED -> "Reporté"
            MatchState.SCHEDULED -> "À venir"
        }
    }

    private fun mapEventType(rawType: String, isScoring: Boolean): MatchEventType {
        val t = rawType.lowercase(Locale.ROOT)
        return when {
            t.contains("own goal") -> MatchEventType.OWN_GOAL
            t.contains("penalty") && isScoring -> MatchEventType.PENALTY_GOAL
            isScoring || t.contains("goal") -> MatchEventType.GOAL
            t.contains("red card") -> MatchEventType.RED_CARD
            t.contains("yellow card") -> MatchEventType.YELLOW_CARD
            t.contains("substitution") -> MatchEventType.SUBSTITUTION
            t.contains("var") || t.contains("video") -> MatchEventType.VAR
            else -> MatchEventType.OTHER
        }
    }

    private fun cleanEventPlayerName(raw: String, typeText: String): String {
        return raw.removePrefix("$typeText - ").trim()
    }

    private fun mapBoxscoreStats(boxscore: EspnBoxscoreDto?, homeId: String): List<MatchStatRow> {
        val teams = boxscore?.teams.orEmpty()
        if (teams.size < 2) return emptyList()
        val homeStats = (teams.firstOrNull { it.team?.id == homeId || it.homeAway == "home" } ?: teams[0])
            .statistics.orEmpty().associateBy { it.name.orEmpty() }
        val awayStats = (teams.firstOrNull { it.team?.id != homeId && it.homeAway == "away" } ?: teams[1])
            .statistics.orEmpty().associateBy { it.name.orEmpty() }

        val orderedKeys = listOf(
            "possessionPct" to "Possession",
            "totalShots" to "Tirs",
            "shotsOnTarget" to "Tirs cadrés",
            "wonCorners" to "Corners",
            "foulsCommitted" to "Fautes",
            "offsides" to "Hors-jeux",
            "yellowCards" to "Cartons jaunes",
            "redCards" to "Cartons rouges",
            "saves" to "Arrêts"
        )

        return orderedKeys.mapNotNull { (key, labelFr) ->
            val hVal = homeStats[key]?.displayValue ?: return@mapNotNull null
            val aVal = awayStats[key]?.displayValue ?: return@mapNotNull null
            val hNum = hVal.replace("%", "").toFloatOrNull() ?: 0f
            val aNum = aVal.replace("%", "").toFloatOrNull() ?: 0f
            val total = hNum + aNum
            val fraction = if (total > 0f) hNum / total else 0.5f
            MatchStatRow(
                labelFr = labelFr,
                homeValueDisplay = if (key == "possessionPct" && !hVal.endsWith("%")) "$hVal%" else hVal,
                awayValueDisplay = if (key == "possessionPct" && !aVal.endsWith("%")) "$aVal%" else aVal,
                homeFraction = fraction.coerceIn(0f, 1f)
            )
        }
    }

    private fun mapRoster(dto: EspnRosterDto): TeamRoster {
        val players = dto.roster.orEmpty().map { p ->
            PlayerLineup(
                id = p.athlete?.id ?: p.athlete?.displayName.orEmpty(),
                jersey = p.jersey.orEmpty(),
                name = p.athlete?.displayName ?: p.athlete?.shortName ?: "Joueur",
                positionFr = translatePosition(p.position?.abbreviation),
                isStarter = p.starter == true,
                isCaptain = p.captain == true
            )
        }
        return TeamRoster(
            teamName = dto.team?.shortDisplayName ?: dto.team?.displayName ?: "Équipe",
            formation = dto.formation,
            starters = players.filter { it.isStarter },
            substitutes = players.filter { !it.isStarter }
        )
    }

    private fun translatePosition(abbr: String?): String {
        return when (abbr?.uppercase(Locale.ROOT)) {
            "G", "GK" -> "GAR"
            "D", "DF", "CB", "LB", "RB", "CD", "WB" -> "DEF"
            "M", "MF", "CM", "CDM", "CAM", "LM", "RM" -> "MIL"
            "F", "FW", "ST", "CF", "LW", "RW" -> "ATT"
            else -> abbr.orEmpty()
        }
    }

    private fun parseFormList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.uppercase(Locale.ROOT).takeLast(5).map { ch ->
            when (ch) {
                'W' -> "V"
                'D' -> "N"
                'L' -> "D"
                else -> ch.toString()
            }
        }
    }

    private fun parseIsoMillis(iso: String?): Long {
        if (iso.isNullOrBlank()) return System.currentTimeMillis()
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        for (pattern in formats) {
            runCatching {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (pattern.endsWith("'Z'")) {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = sdf.parse(iso)
                if (parsed != null) return parsed.time
            }
        }
        return System.currentTimeMillis()
    }

    private fun formatLocalTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.FRANCE)
        return sdf.format(Date(millis))
    }
}
