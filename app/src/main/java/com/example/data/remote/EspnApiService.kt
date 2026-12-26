package com.example.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface EspnApiService {
  @GET("apis/site/v2/sports/soccer/{league}/scoreboard")
  suspend fun getScoreboard(
    @Path("league") leagueSlug: String,
    @Query("dates") dateYyyyMmDd: String? = null,
    @Query("limit") limit: Int = 50,
  ): ResponseBody

  @GET("apis/site/v2/sports/soccer/{league}/summary")
  suspend fun getMatchSummary(
    @Path("league") leagueSlug: String,
    @Query("event") eventId: String,
  ): ResponseBody
}
