package com.example.data.remote

import com.example.data.model.EventType
import com.example.data.model.LineupPlayer
import com.example.data.model.MatchDetail
import com.example.data.model.MatchEvent
import com.example.data.model.MatchStatus
import com.example.data.model.MatchSummary
import com.example.data.model.StatComparison
import com.example.data.model.SupportedLeagues
import com.example.data.model.TeamSide
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import org.json.JSONArray
import org.json.JSONObject

object EspnJsonParser {

  private val isoFormats =
    listOf(
      "yyyy-MM-dd'T'HH:mm'Z'",
      "yyyy-MM-dd'T'HH:mm:ss'Z'",
      "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
    )

  fun parseScoreboard(jsonString: String, leagueSlug: String): List<MatchSummary> {
    val root = JSONObject(jsonString)
    val events = root.optJSONArray("events") ?: return emptyList()
    val leagueInfo = SupportedLeagues.findBySlug(leagueSlug)
    val results = mutableListOf<MatchSummary>()

    for (i in 0 until events.length()) {
      val eventObj = events.optJSONObject(i) ?: continue
      val eventId = eventObj.optString("id").takeIf { it.isNotBlank() } ?: continue
      val competitions = eventObj.optJSONArray("competitions") ?: continue
      val comp = competitions.optJSONObject(0) ?: continue
      val competitors = comp.optJSONArray("competitors") ?: continue

      var homeObj: JSONObject? = null
      var awayObj: JSONObject? = null
      for (c in 0 until competitors.length()) {
        val item = competitors.optJSONObject(c) ?: continue
        when (item.optString("homeAway")) {
          "home" -> homeObj = item
          "away" -> awayObj = item
        }
      }
      if (homeObj == null || awayObj == null) continue

      val statusObj = comp.optJSONObject("status") ?: eventObj.optJSONObject("status")
      val typeObj = statusObj?.optJSONObject("type")
      val state = typeObj?.optString("state") ?: "pre"
      val detail = typeObj?.optString("detail") ?: ""
      val shortDetail = typeObj?.optString("shortDetail") ?: ""
      val statusName = typeObj?.optString("name") ?: ""
      val clockDisplay =
        when {
          statusName.contains("HALFTIME", ignoreCase = true) ||
            shortDetail.equals("HT", ignoreCase = true) -> "استراحة"
          state == "in" -> statusObj?.optString("displayClock")?.takeIf { it.isNotBlank() } ?: shortDetail
          state == "post" -> "انتهت"
          statusName.contains("POSTPONED", ignoreCase = true) -> "مؤجلة"
          else -> shortDetail.ifBlank { detail }
        }
      val status = mapStatus(state, statusName, shortDetail)
      val kickoffIso = comp.optString("date").ifBlank { eventObj.optString("date") }
      val venueName = comp.optJSONObject("venue")?.optString("fullName")?.takeIf { it.isNotBlank() }
      val broadcastLabel = extractBroadcastLabel(comp)

      results.add(
        MatchSummary(
          eventId = eventId,
          leagueSlug = leagueSlug,
          leagueNameAr = leagueInfo.nameAr,
          homeTeam = extractTeamName(homeObj),
          awayTeam = extractTeamName(awayObj),
          homeScore = homeObj.optString("score").ifBlank { if (status == MatchStatus.UPCOMING) "-" else "0" },
          awayScore = awayObj.optString("score").ifBlank { if (status == MatchStatus.UPCOMING) "-" else "0" },
          homeLogoUrl = extractTeamLogo(homeObj),
          awayLogoUrl = extractTeamLogo(awayObj),
          status = status,
          clockDisplay = clockDisplay,
          kickoffIso = kickoffIso,
          kickoffTimeDisplay = formatKickoffTime(kickoffIso),
          venueName = venueName,
          broadcastLabel = broadcastLabel,
        )
      )
    }

    return results
  }

  fun parseSummary(jsonString: String, leagueSlug: String, eventId: String): MatchDetail? {
    val root = JSONObject(jsonString)
    val header = root.optJSONObject("header") ?: return null
    val competitions = header.optJSONArray("competitions") ?: return null
    val comp = competitions.optJSONObject(0) ?: return null
    val competitors = comp.optJSONArray("competitors") ?: return null

    var homeObj: JSONObject? = null
    var awayObj: JSONObject? = null
    for (c in 0 until competitors.length()) {
      val item = competitors.optJSONObject(c) ?: continue
      when (item.optString("homeAway")) {
        "home" -> homeObj = item
        "away" -> awayObj = item
      }
    }
    if (homeObj == null || awayObj == null) return null

    val homeTeamId = homeObj.optJSONObject("team")?.optString("id") ?: ""
    val awayTeamId = awayObj.optJSONObject("team")?.optString("id") ?: ""

    val statusObj = comp.optJSONObject("status")
    val typeObj = statusObj?.optJSONObject("type")
    val state = typeObj?.optString("state") ?: "pre"
    val statusName = typeObj?.optString("name") ?: ""
    val shortDetail = typeObj?.optString("shortDetail") ?: ""
    val status = mapStatus(state, statusName, shortDetail)
    val clockDisplay =
      when {
        status == MatchStatus.HALFTIME -> "استراحة"
        status == MatchStatus.LIVE -> statusObj?.optString("displayClock")?.takeIf { it.isNotBlank() } ?: shortDetail
        status == MatchStatus.FINISHED -> "انتهت"
        status == MatchStatus.POSTPONED -> "مؤجلة"
        else -> shortDetail
      }
    val kickoffIso = comp.optString("date")
    val gameInfo = root.optJSONObject("gameInfo")
    val venueObj = gameInfo?.optJSONObject("venue") ?: comp.optJSONObject("venue")
    val venueName = venueObj?.optString("fullName")?.takeIf { it.isNotBlank() }
    val attendance =
      gameInfo?.optInt("attendance", 0)?.takeIf { it > 0 }?.let { "%,d".format(Locale.US, it) }
    val referee = extractReferee(gameInfo)

    val summary =
      MatchSummary(
        eventId = eventId,
        leagueSlug = leagueSlug,
        leagueNameAr = SupportedLeagues.findBySlug(leagueSlug).nameAr,
        homeTeam = extractTeamName(homeObj),
        awayTeam = extractTeamName(awayObj),
        homeScore = homeObj.optString("score").ifBlank { if (status == MatchStatus.UPCOMING) "-" else "0" },
        awayScore = awayObj.optString("score").ifBlank { if (status == MatchStatus.UPCOMING) "-" else "0" },
        homeLogoUrl = extractTeamLogo(homeObj),
        awayLogoUrl = extractTeamLogo(awayObj),
        status = status,
        clockDisplay = clockDisplay,
        kickoffIso = kickoffIso,
        kickoffTimeDisplay = formatKickoffTime(kickoffIso),
        venueName = venueName,
        broadcastLabel = extractBroadcastLabel(comp),
      )

    val events = parseKeyEvents(root.optJSONArray("keyEvents"), homeTeamId, awayTeamId)
    val stats = parseStats(root.optJSONObject("boxscore")?.optJSONArray("teams"), homeTeamId, awayTeamId)
    val (homeLineup, awayLineup) = parseRosters(root.optJSONArray("rosters"), homeTeamId, awayTeamId)

    return MatchDetail(
      summary = summary,
      events = events,
      stats = stats,
      homeLineup = homeLineup,
      awayLineup = awayLineup,
      attendance = attendance,
      referee = referee,
    )
  }

  private fun parseKeyEvents(
    keyEvents: JSONArray?,
    homeTeamId: String,
    awayTeamId: String,
  ): List<MatchEvent> {
    if (keyEvents == null) return emptyList()
    val list = mutableListOf<MatchEvent>()
    for (i in 0 until keyEvents.length()) {
      val ev = keyEvents.optJSONObject(i) ?: continue
      val typeText = ev.optJSONObject("type")?.optString("text") ?: ""
      val type =
        when {
          typeText.contains("Own Goal", true) -> EventType.OWN_GOAL
          typeText.contains("Penalty", true) && typeText.contains("Goal", true) -> EventType.PENALTY_GOAL
          typeText.contains("Goal", true) -> EventType.GOAL
          typeText.contains("Yellow Card", true) -> EventType.YELLOW_CARD
          typeText.contains("Red Card", true) -> EventType.RED_CARD
          typeText.contains("Substitution", true) -> EventType.SUBSTITUTION
          else -> continue
        }
      val teamId = ev.optJSONObject("team")?.optString("id") ?: ""
      val side =
        when (teamId) {
          homeTeamId -> TeamSide.HOME
          awayTeamId -> TeamSide.AWAY
          else -> TeamSide.NEUTRAL
        }
      val participants = ev.optJSONArray("participants")
      val playerName =
        participants?.optJSONObject(0)?.optJSONObject("athlete")?.optString("displayName")
          ?.takeIf { it.isNotBlank() }
          ?: ev.optString("shortText").ifBlank { ev.optString("text") }
      val minute = ev.optJSONObject("clock")?.optString("displayValue") ?: ""
      val detailText =
        when (type) {
          EventType.GOAL -> "هدف"
          EventType.OWN_GOAL -> "هدف عكسي"
          EventType.PENALTY_GOAL -> "ركلة جزاء"
          EventType.YELLOW_CARD -> "بطاقة صفراء"
          EventType.RED_CARD -> "بطاقة حمراء"
          EventType.SUBSTITUTION -> "تبديل"
          EventType.OTHER -> typeText
        }
      list.add(
        MatchEvent(
          id = ev.optString("id").ifBlank { "$i-$minute" },
          minuteDisplay = minute,
          teamSide = side,
          type = type,
          playerName = playerName,
          detailText = detailText,
        )
      )
    }
    return list.reversed()
  }

  private fun parseStats(
    teamsArray: JSONArray?,
    homeTeamId: String,
    awayTeamId: String,
  ): List<StatComparison> {
    if (teamsArray == null || teamsArray.length() < 2) return emptyList()
    var homeStats: JSONArray? = null
    var awayStats: JSONArray? = null
    for (i in 0 until teamsArray.length()) {
      val t = teamsArray.optJSONObject(i) ?: continue
      val tid = t.optJSONObject("team")?.optString("id") ?: ""
      val stats = t.optJSONArray("statistics")
      if (tid == homeTeamId || (homeStats == null && i == 0)) {
        homeStats = stats
      } else if (tid == awayTeamId || awayStats == null) {
        awayStats = stats
      }
    }
    if (homeStats == null || awayStats == null) return emptyList()

    val desiredStats =
      listOf(
        "possessionPct" to "الاستحواذ",
        "totalShots" to "التسديدات",
        "shotsOnTarget" to "تسديدات على المرمى",
        "wonCorners" to "الركنيات",
        "foulsCommitted" to "الأخطاء",
        "yellowCards" to "بطاقات صفراء",
        "redCards" to "بطاقات حمراء",
        "offsides" to "التسلل",
        "saves" to "تصديات الحارس",
      )

    val homeMap = statsArrayToMap(homeStats)
    val awayMap = statsArrayToMap(awayStats)

    return desiredStats.mapNotNull { (key, labelAr) ->
      val hRaw = homeMap[key] ?: return@mapNotNull null
      val aRaw = awayMap[key] ?: return@mapNotNull null
      val hNum = hRaw.replace("%", "").toFloatOrNull() ?: 0f
      val aNum = aRaw.replace("%", "").toFloatOrNull() ?: 0f
      val total = hNum + aNum
      val fraction = if (total > 0f) (hNum / total).coerceIn(0.05f, 0.95f) else 0.5f
      val suffix = if (key == "possessionPct" && !hRaw.endsWith("%")) "%" else ""
      StatComparison(
        key = key,
        labelAr = labelAr,
        homeValue = "$hRaw$suffix",
        awayValue = "$aRaw$suffix",
        homeFraction = fraction,
      )
    }
  }

  private fun statsArrayToMap(array: JSONArray): Map<String, String> {
    val map = mutableMapOf<String, String>()
    for (i in 0 until array.length()) {
      val obj = array.optJSONObject(i) ?: continue
      val name = obj.optString("name")
      val value = obj.optString("displayValue")
      if (name.isNotBlank() && value.isNotBlank()) {
        map[name] = value
      }
    }
    return map
  }

  private fun parseRosters(
    rosters: JSONArray?,
    homeTeamId: String,
    awayTeamId: String,
  ): Pair<List<LineupPlayer>, List<LineupPlayer>> {
    if (rosters == null) return emptyList<LineupPlayer>() to emptyList()
    var homeList = emptyList<LineupPlayer>()
    var awayList = emptyList<LineupPlayer>()
    for (i in 0 until rosters.length()) {
      val teamRoster = rosters.optJSONObject(i) ?: continue
      val tid = teamRoster.optJSONObject("team")?.optString("id") ?: ""
      val homeAway = teamRoster.optString("homeAway")
      val playersJson = teamRoster.optJSONArray("roster") ?: continue
      val players = mutableListOf<LineupPlayer>()
      for (p in 0 until playersJson.length()) {
        val playerObj = playersJson.optJSONObject(p) ?: continue
        val athlete = playerObj.optJSONObject("athlete") ?: continue
        players.add(
          LineupPlayer(
            name = athlete.optString("displayName").ifBlank { athlete.optString("shortName") },
            jersey = playerObj.optString("jersey"),
            position = playerObj.optJSONObject("position")?.optString("abbreviation") ?: "",
            isStarter = playerObj.optBoolean("starter", false),
          )
        )
      }
      val sorted = players.sortedByDescending { it.isStarter }
      if (homeAway == "home" || tid == homeTeamId) {
        homeList = sorted
      } else if (homeAway == "away" || tid == awayTeamId) {
        awayList = sorted
      }
    }
    return homeList to awayList
  }

  private fun mapStatus(state: String, statusName: String, shortDetail: String): MatchStatus =
    when {
      statusName.contains("HALFTIME", true) || shortDetail.equals("HT", true) -> MatchStatus.HALFTIME
      statusName.contains("POSTPONED", true) || statusName.contains("CANCELED", true) -> MatchStatus.POSTPONED
      state == "in" -> MatchStatus.LIVE
      state == "post" -> MatchStatus.FINISHED
      else -> MatchStatus.UPCOMING
    }

  private fun extractTeamName(competitor: JSONObject): String {
    val team = competitor.optJSONObject("team") ?: return ""
    return team.optString("shortDisplayName").ifBlank { team.optString("displayName") }
  }

  private fun extractTeamLogo(competitor: JSONObject): String? {
    val team = competitor.optJSONObject("team") ?: return null
    val direct = team.optString("logo")
    if (direct.isNotBlank()) return direct
    val logos = team.optJSONArray("logos")
    return logos?.optJSONObject(0)?.optString("href")?.takeIf { it.isNotBlank() }
  }

  private fun extractBroadcastLabel(comp: JSONObject): String? {
    val broadcasts = comp.optJSONArray("broadcasts") ?: return null
    val names = mutableListOf<String>()
    for (i in 0 until broadcasts.length()) {
      val b = broadcasts.optJSONObject(i) ?: continue
      val arr = b.optJSONArray("names") ?: continue
      for (j in 0 until arr.length()) {
        val name = arr.optString(j)
        if (name.isNotBlank()) names.add(name)
      }
    }
    return names.distinct().take(2).joinToString(" • ").takeIf { it.isNotBlank() }
  }

  private fun extractReferee(gameInfo: JSONObject?): String? {
    val officials = gameInfo?.optJSONArray("officials") ?: return null
    return officials.optJSONObject(0)?.optString("displayName")?.takeIf { it.isNotBlank() }
  }

  fun formatKickoffTime(isoString: String): String {
    if (isoString.isBlank()) return "--:--"
    for (pattern in isoFormats) {
      try {
        val parser = SimpleDateFormat(pattern, Locale.US).apply {
          timeZone = TimeZone.getTimeZone("UTC")
        }
        val parsed = parser.parse(isoString) ?: continue
        val out = SimpleDateFormat("HH:mm", Locale.US).apply {
          timeZone = TimeZone.getDefault()
        }
        return out.format(parsed)
      } catch (_: Exception) {
        // try next format
      }
    }
    return "--:--"
  }
}
