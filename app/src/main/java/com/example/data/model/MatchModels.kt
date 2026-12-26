package com.example.data.model

enum class MatchStatus {
  LIVE,
  HALFTIME,
  UPCOMING,
  FINISHED,
  POSTPONED,
}

data class MatchSummary(
  val eventId: String,
  val leagueSlug: String,
  val leagueNameAr: String,
  val homeTeam: String,
  val awayTeam: String,
  val homeScore: String,
  val awayScore: String,
  val homeLogoUrl: String?,
  val awayLogoUrl: String?,
  val status: MatchStatus,
  val clockDisplay: String,
  val kickoffIso: String,
  val kickoffTimeDisplay: String,
  val venueName: String?,
  val broadcastLabel: String?,
  val isFavorite: Boolean = false,
)

enum class EventType {
  GOAL,
  OWN_GOAL,
  PENALTY_GOAL,
  YELLOW_CARD,
  RED_CARD,
  SUBSTITUTION,
  OTHER,
}

enum class TeamSide {
  HOME,
  AWAY,
  NEUTRAL,
}

data class MatchEvent(
  val id: String,
  val minuteDisplay: String,
  val teamSide: TeamSide,
  val type: EventType,
  val playerName: String,
  val detailText: String,
)

data class StatComparison(
  val key: String,
  val labelAr: String,
  val homeValue: String,
  val awayValue: String,
  val homeFraction: Float,
)

data class LineupPlayer(
  val name: String,
  val jersey: String,
  val position: String,
  val isStarter: Boolean,
)

data class MatchDetail(
  val summary: MatchSummary,
  val events: List<MatchEvent>,
  val stats: List<StatComparison>,
  val homeLineup: List<LineupPlayer>,
  val awayLineup: List<LineupPlayer>,
  val attendance: String?,
  val referee: String?,
)

data class StreamChannel(
  val id: Long = 0,
  val name: String,
  val streamUrl: String,
  val category: String,
  val logoUrl: String? = null,
  val isFavorite: Boolean = false,
  val isDemo: Boolean = false,
  val isLiveCatalog: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}
