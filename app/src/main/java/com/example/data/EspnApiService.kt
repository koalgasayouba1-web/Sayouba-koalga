package com.example.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface EspnApiService {
    @GET("apis/site/v2/sports/soccer/{league}/scoreboard")
    suspend fun getScoreboard(
        @Path("league") league: String,
        @Query("dates") dates: String? = null,
        @Query("limit") limit: Int = 50
    ): EspnScoreboardResponse

    @GET("apis/site/v2/sports/soccer/{league}/summary")
    suspend fun getMatchSummary(
        @Path("league") league: String,
        @Query("event") eventId: String
    ): EspnSummaryResponse

    @GET("apis/v2/sports/soccer/{league}/standings")
    suspend fun getStandings(
        @Path("league") league: String
    ): EspnStandingsResponse

    @GET("apis/site/v2/sports/soccer/{league}/news")
    suspend fun getNews(
        @Path("league") league: String,
        @Query("limit") limit: Int = 20
    ): EspnNewsResponse
}
