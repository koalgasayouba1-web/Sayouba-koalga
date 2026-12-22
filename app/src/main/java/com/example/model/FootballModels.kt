package com.example.model

enum class AppTab {
    LIVE,
    NEWS,
    STANDINGS,
    FAVORITES
}

enum class ThemeMode(val labelFr: String) {
    DARK("Stade nocturne"),
    LIGHT("Édition jour"),
    SYSTEM("Système")
}

enum class MatchState {
    LIVE,
    HALFTIME,
    SCHEDULED,
    FINISHED,
    POSTPONED
}

enum class MatchEventType {
    GOAL,
    OWN_GOAL,
    PENALTY_GOAL,
    YELLOW_CARD,
    RED_CARD,
    SUBSTITUTION,
    VAR,
    OTHER
}

data class LeagueInfo(
    val code: String,
    val nameFr: String,
    val shortNameFr: String,
    val countryFr: String,
    val badgeColorHex: Long,
    val priority: Int,
    val hasStandings: Boolean = true,
    val championsSpots: Int = 4,
    val europaSpots: Int = 5,
    val conferenceSpots: Int = 6,
    val relegationStartRank: Int = 18
)

data class TeamInfo(
    val id: String,
    val name: String,
    val shortName: String,
    val abbreviation: String,
    val logoUrl: String?,
    val score: String?,
    val isHome: Boolean,
    val isWinner: Boolean = false
)

data class FootballMatch(
    val id: String,
    val league: LeagueInfo,
    val kickoffMillis: Long,
    val kickoffTimeLabel: String,
    val statusState: MatchState,
    val minuteDisplay: String,
    val statusDetailFr: String,
    val homeTeam: TeamInfo,
    val awayTeam: TeamInfo,
    val venue: String?,
    val city: String?,
    val broadcast: String?,
    val attendance: Int? = null
) {
    val isLive: Boolean
        get() = statusState == MatchState.LIVE || statusState == MatchState.HALFTIME
}

data class MatchEvent(
    val id: String,
    val minute: String,
    val type: MatchEventType,
    val isHomeTeam: Boolean,
    val playerName: String,
    val secondaryText: String?,
    val scoreAfter: String?
)

data class MatchStatRow(
    val labelFr: String,
    val homeValueDisplay: String,
    val awayValueDisplay: String,
    val homeFraction: Float
)

data class PlayerLineup(
    val id: String,
    val jersey: String,
    val name: String,
    val positionFr: String,
    val isStarter: Boolean,
    val isCaptain: Boolean
)

data class TeamRoster(
    val teamName: String,
    val formation: String?,
    val starters: List<PlayerLineup>,
    val substitutes: List<PlayerLineup>
)

data class MatchDetail(
    val match: FootballMatch,
    val events: List<MatchEvent>,
    val stats: List<MatchStatRow>,
    val homeRoster: TeamRoster?,
    val awayRoster: TeamRoster?,
    val referee: String?,
    val stadiumCapacity: Int?,
    val homeForm: List<String>,
    val awayForm: List<String>
)

data class StandingRow(
    val rank: Int,
    val teamId: String,
    val teamName: String,
    val abbreviation: String,
    val logoUrl: String?,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDiff: Int,
    val points: Int,
    val note: String?
)

data class LeagueStandings(
    val league: LeagueInfo,
    val seasonLabel: String,
    val rows: List<StandingRow>
)

data class NewsArticle(
    val id: String,
    val title: String,
    val summary: String,
    val source: String,
    val category: String,
    val publishedAtMillis: Long,
    val imageUrl: String?,
    val articleUrl: String
)

data class FavoriteClub(
    val id: String,
    val name: String,
    val shortName: String,
    val logoUrl: String?,
    val leagueCode: String
) {
    fun encode(): String {
        val safeLogo = logoUrl.orEmpty().replace("|", "")
        val safeName = name.replace("|", " ")
        val safeShort = shortName.replace("|", " ")
        return "$id|$safeName|$safeShort|$safeLogo|$leagueCode"
    }

    companion object {
        fun decode(raw: String): FavoriteClub? {
            val parts = raw.split("|")
            if (parts.size < 5) return null
            return FavoriteClub(
                id = parts[0],
                name = parts[1],
                shortName = parts[2],
                logoUrl = parts[3].ifBlank { null },
                leagueCode = parts[4]
            )
        }
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val messageFr: String) : UiState<Nothing>
}
