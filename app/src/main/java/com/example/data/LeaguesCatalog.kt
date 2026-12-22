package com.example.data

import com.example.model.FavoriteClub
import com.example.model.LeagueInfo

object LeaguesCatalog {
    val LIGUE_1 = LeagueInfo(
        code = "fra.1",
        nameFr = "Ligue 1 McDonald's",
        shortNameFr = "Ligue 1",
        countryFr = "France",
        badgeColorHex = 0xFF00E676,
        priority = 1,
        hasStandings = true,
        championsSpots = 3,
        europaSpots = 5,
        conferenceSpots = 6,
        relegationStartRank = 16
    )

    val CHAMPIONS_LEAGUE = LeagueInfo(
        code = "uefa.champions",
        nameFr = "Ligue des Champions",
        shortNameFr = "Champions",
        countryFr = "Europe",
        badgeColorHex = 0xFF2E8BFF,
        priority = 0,
        hasStandings = true,
        championsSpots = 8,
        europaSpots = 24,
        conferenceSpots = 0,
        relegationStartRank = 25
    )

    val PREMIER_LEAGUE = LeagueInfo(
        code = "eng.1",
        nameFr = "Premier League",
        shortNameFr = "Premier League",
        countryFr = "Angleterre",
        badgeColorHex = 0xFF9C4DFF,
        priority = 2,
        hasStandings = true,
        championsSpots = 4,
        europaSpots = 5,
        conferenceSpots = 6,
        relegationStartRank = 18
    )

    val LA_LIGA = LeagueInfo(
        code = "esp.1",
        nameFr = "LaLiga EA Sports",
        shortNameFr = "LaLiga",
        countryFr = "Espagne",
        badgeColorHex = 0xFFFF6B35,
        priority = 3,
        hasStandings = true,
        championsSpots = 4,
        europaSpots = 5,
        conferenceSpots = 6,
        relegationStartRank = 18
    )

    val SERIE_A = LeagueInfo(
        code = "ita.1",
        nameFr = "Serie A Enilive",
        shortNameFr = "Serie A",
        countryFr = "Italie",
        badgeColorHex = 0xFF26C6DA,
        priority = 4,
        hasStandings = true,
        championsSpots = 4,
        europaSpots = 5,
        conferenceSpots = 6,
        relegationStartRank = 18
    )

    val BUNDESLIGA = LeagueInfo(
        code = "ger.1",
        nameFr = "Bundesliga",
        shortNameFr = "Bundesliga",
        countryFr = "Allemagne",
        badgeColorHex = 0xFFFF3B5C,
        priority = 5,
        hasStandings = true,
        championsSpots = 4,
        europaSpots = 5,
        conferenceSpots = 6,
        relegationStartRank = 16
    )

    val EUROPA_LEAGUE = LeagueInfo(
        code = "uefa.europa",
        nameFr = "Ligue Europa",
        shortNameFr = "Europa",
        countryFr = "Europe",
        badgeColorHex = 0xFFFF8A3D,
        priority = 6,
        hasStandings = false
    )

    val allLeagues: List<LeagueInfo> = listOf(
        CHAMPIONS_LEAGUE,
        LIGUE_1,
        PREMIER_LEAGUE,
        LA_LIGA,
        SERIE_A,
        BUNDESLIGA,
        EUROPA_LEAGUE
    )

    val standingsLeagues: List<LeagueInfo> = listOf(
        LIGUE_1,
        PREMIER_LEAGUE,
        LA_LIGA,
        SERIE_A,
        BUNDESLIGA,
        CHAMPIONS_LEAGUE
    )

    fun byCode(code: String): LeagueInfo? = allLeagues.firstOrNull { it.code == code }

    val suggestedClubs: List<FavoriteClub> = listOf(
        FavoriteClub("160", "Paris Saint-Germain", "PSG", "https://a.espncdn.com/i/teamlogos/soccer/500/160.png", "fra.1"),
        FavoriteClub("176", "Olympique de Marseille", "OM", "https://a.espncdn.com/i/teamlogos/soccer/500/176.png", "fra.1"),
        FavoriteClub("167", "Olympique Lyonnais", "OL", "https://a.espncdn.com/i/teamlogos/soccer/500/167.png", "fra.1"),
        FavoriteClub("174", "AS Monaco", "Monaco", "https://a.espncdn.com/i/teamlogos/soccer/500/174.png", "fra.1"),
        FavoriteClub("166", "LOSC Lille", "Lille", "https://a.espncdn.com/i/teamlogos/soccer/500/166.png", "fra.1"),
        FavoriteClub("86", "Real Madrid", "Real Madrid", "https://a.espncdn.com/i/teamlogos/soccer/500/86.png", "esp.1"),
        FavoriteClub("83", "FC Barcelone", "Barça", "https://a.espncdn.com/i/teamlogos/soccer/500/83.png", "esp.1"),
        FavoriteClub("359", "Arsenal", "Arsenal", "https://a.espncdn.com/i/teamlogos/soccer/500/359.png", "eng.1"),
        FavoriteClub("364", "Liverpool", "Liverpool", "https://a.espncdn.com/i/teamlogos/soccer/500/364.png", "eng.1"),
        FavoriteClub("132", "Bayern Munich", "Bayern", "https://a.espncdn.com/i/teamlogos/soccer/500/132.png", "ger.1"),
    )
}
