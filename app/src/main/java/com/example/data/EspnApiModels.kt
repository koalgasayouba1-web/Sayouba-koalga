package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = false)
data class EspnScoreboardResponse(
    val events: List<EspnEventDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnEventDto(
    val id: String? = null,
    val date: String? = null,
    val name: String? = null,
    val competitions: List<EspnCompetitionDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnCompetitionDto(
    val id: String? = null,
    val date: String? = null,
    val attendance: Int? = null,
    val venue: EspnVenueDto? = null,
    val competitors: List<EspnCompetitorDto>? = null,
    val status: EspnStatusDto? = null,
    val broadcasts: List<EspnBroadcastDto>? = null,
    val officials: List<EspnOfficialDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnVenueDto(
    val fullName: String? = null,
    val capacity: Int? = null,
    val address: EspnAddressDto? = null
)

@JsonClass(generateAdapter = false)
data class EspnAddressDto(
    val city: String? = null,
    val country: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnBroadcastDto(
    val names: List<String>? = null
)

@JsonClass(generateAdapter = false)
data class EspnOfficialDto(
    val fullName: String? = null,
    val displayName: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnCompetitorDto(
    val id: String? = null,
    val homeAway: String? = null,
    val winner: Boolean? = null,
    val score: String? = null,
    val form: String? = null,
    val team: EspnTeamDto? = null
)

@JsonClass(generateAdapter = false)
data class EspnTeamDto(
    val id: String? = null,
    val name: String? = null,
    val displayName: String? = null,
    val shortDisplayName: String? = null,
    val abbreviation: String? = null,
    val logo: String? = null,
    val logos: List<EspnLogoDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnLogoDto(
    val href: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnStatusDto(
    val clock: Double? = null,
    val displayClock: String? = null,
    val period: Int? = null,
    val type: EspnStatusTypeDto? = null
)

@JsonClass(generateAdapter = false)
data class EspnStatusTypeDto(
    val name: String? = null,
    val state: String? = null,
    val completed: Boolean? = null,
    val description: String? = null,
    val detail: String? = null,
    val shortDetail: String? = null
)

// Summary endpoint DTOs
@JsonClass(generateAdapter = false)
data class EspnSummaryResponse(
    val header: EspnSummaryHeaderDto? = null,
    val gameInfo: EspnGameInfoDto? = null,
    val keyEvents: List<EspnKeyEventDto>? = null,
    val boxscore: EspnBoxscoreDto? = null,
    val rosters: List<EspnRosterDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnSummaryHeaderDto(
    val competitions: List<EspnCompetitionDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnGameInfoDto(
    val venue: EspnVenueDto? = null,
    val attendance: Int? = null,
    val officials: List<EspnOfficialDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnKeyEventDto(
    val id: String? = null,
    val type: EspnEventTypeDto? = null,
    val text: String? = null,
    val shortText: String? = null,
    val clock: EspnClockDto? = null,
    val team: EspnTeamRefDto? = null,
    val participants: List<EspnParticipantDto>? = null,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val scoringPlay: Boolean? = null
)

@JsonClass(generateAdapter = false)
data class EspnEventTypeDto(
    val id: String? = null,
    val text: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnClockDto(
    val value: Double? = null,
    val displayValue: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnTeamRefDto(
    val id: String? = null,
    val displayName: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnParticipantDto(
    val athlete: EspnAthleteRefDto? = null
)

@JsonClass(generateAdapter = false)
data class EspnAthleteRefDto(
    val displayName: String? = null,
    val shortName: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnBoxscoreDto(
    val teams: List<EspnBoxscoreTeamDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnBoxscoreTeamDto(
    val team: EspnTeamDto? = null,
    val homeAway: String? = null,
    val statistics: List<EspnTeamStatDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnTeamStatDto(
    val name: String? = null,
    val displayValue: String? = null,
    val label: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnRosterDto(
    val homeAway: String? = null,
    val formation: String? = null,
    val team: EspnTeamDto? = null,
    val roster: List<EspnRosterPlayerDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnRosterPlayerDto(
    val athlete: EspnPlayerAthleteDto? = null,
    val jersey: String? = null,
    val starter: Boolean? = null,
    val position: EspnPositionDto? = null,
    val captain: Boolean? = null
)

@JsonClass(generateAdapter = false)
data class EspnPlayerAthleteDto(
    val id: String? = null,
    val displayName: String? = null,
    val shortName: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnPositionDto(
    val abbreviation: String? = null,
    val displayName: String? = null
)

// Standings endpoint DTOs
@JsonClass(generateAdapter = false)
data class EspnStandingsResponse(
    val children: List<EspnStandingChildDto>? = null,
    val seasons: List<EspnSeasonDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnSeasonDto(
    val year: Int? = null,
    val displayName: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnStandingChildDto(
    val name: String? = null,
    val standings: EspnStandingTableDto? = null
)

@JsonClass(generateAdapter = false)
data class EspnStandingTableDto(
    val seasonDisplayName: String? = null,
    val entries: List<EspnStandingEntryDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnStandingEntryDto(
    val team: EspnTeamDto? = null,
    val note: EspnStandingNoteDto? = null,
    val stats: List<EspnStandingStatDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnStandingNoteDto(
    val description: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnStandingStatDto(
    val name: String? = null,
    val value: Double? = null,
    val displayValue: String? = null
)

// ESPN Fallback News DTOs
@JsonClass(generateAdapter = false)
data class EspnNewsResponse(
    val articles: List<EspnNewsArticleDto>? = null
)

@JsonClass(generateAdapter = false)
data class EspnNewsArticleDto(
    val id: Long? = null,
    val headline: String? = null,
    val description: String? = null,
    val published: String? = null,
    val images: List<EspnNewsImageDto>? = null,
    val links: EspnNewsLinksDto? = null
)

@JsonClass(generateAdapter = false)
data class EspnNewsImageDto(
    val url: String? = null
)

@JsonClass(generateAdapter = false)
data class EspnNewsLinksDto(
    val web: EspnNewsWebLinkDto? = null
)

@JsonClass(generateAdapter = false)
data class EspnNewsWebLinkDto(
    val href: String? = null
)
