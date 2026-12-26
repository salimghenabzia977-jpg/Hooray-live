package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferences
import com.example.data.model.MatchStatus
import com.example.data.model.MatchSummary
import com.example.data.model.SupportedLeagues
import com.example.data.model.UiState
import com.example.data.repository.MatchesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MatchesFilterState(
  val selectedLeagueSlug: String = SupportedLeagues.ALL.slug,
  val dateOffsetDays: Int = 0,
  val liveOnly: Boolean = false,
  val searchQuery: String = "",
)

data class MatchesScreenState(
  val uiState: UiState<List<MatchSummary>> = UiState.Loading,
  val filter: MatchesFilterState = MatchesFilterState(),
  val isRefreshing: Boolean = false,
  val liveCount: Int = 0,
  val featuredMatch: MatchSummary? = null,
)

class MatchesViewModel(
  private val repository: MatchesRepository,
  private val userPreferences: UserPreferences,
) : ViewModel() {

  private val rawMatchesState = MutableStateFlow<UiState<List<MatchSummary>>>(UiState.Loading)
  private val filterState = MutableStateFlow(MatchesFilterState())
  private val refreshingState = MutableStateFlow(false)
  private var autoRefreshJob: Job? = null

  val screenState: StateFlow<MatchesScreenState> =
    combine(
      rawMatchesState,
      filterState,
      refreshingState,
      repository.favoriteIdsFlow,
    ) { raw, filter, refreshing, favIds ->
      when (raw) {
        is UiState.Loading ->
          MatchesScreenState(uiState = UiState.Loading, filter = filter, isRefreshing = refreshing)
        is UiState.Error ->
          MatchesScreenState(uiState = raw, filter = filter, isRefreshing = refreshing)
        is UiState.Success -> {
          val withFav = raw.data.map { it.copy(isFavorite = favIds.contains(it.eventId)) }
          val liveCount = withFav.count { it.status == MatchStatus.LIVE || it.status == MatchStatus.HALFTIME }
          val featured =
            withFav.firstOrNull { it.status == MatchStatus.LIVE }
              ?: withFav.firstOrNull { it.status == MatchStatus.HALFTIME }
              ?: withFav.firstOrNull { it.status == MatchStatus.UPCOMING }
              ?: withFav.firstOrNull()

          val filtered =
            withFav.filter { match ->
              val matchesLive =
                !filter.liveOnly || match.status == MatchStatus.LIVE || match.status == MatchStatus.HALFTIME
              val matchesQuery =
                filter.searchQuery.isBlank() ||
                  match.homeTeam.contains(filter.searchQuery, ignoreCase = true) ||
                  match.awayTeam.contains(filter.searchQuery, ignoreCase = true) ||
                  match.leagueNameAr.contains(filter.searchQuery, ignoreCase = true)
              matchesLive && matchesQuery
            }

          MatchesScreenState(
            uiState = UiState.Success(filtered),
            filter = filter,
            isRefreshing = refreshing,
            liveCount = liveCount,
            featuredMatch = featured,
          )
        }
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = MatchesScreenState(),
    )

  init {
    loadMatches(showLoading = true)
    observeAutoRefresh()
  }

  private fun observeAutoRefresh() {
    viewModelScope.launch {
      userPreferences.preferencesFlow.collect { prefs ->
        autoRefreshJob?.cancel()
        if (prefs.autoRefresh) {
          autoRefreshJob =
            viewModelScope.launch {
              while (isActive) {
                delay(30_000L)
                if (filterState.value.dateOffsetDays == 0) {
                  loadMatches(showLoading = false, silent = true)
                }
              }
            }
        }
      }
    }
  }

  fun selectLeague(slug: String) {
    if (filterState.value.selectedLeagueSlug == slug) return
    filterState.value = filterState.value.copy(selectedLeagueSlug = slug)
    loadMatches(showLoading = true)
  }

  fun selectDateOffset(offsetDays: Int) {
    if (filterState.value.dateOffsetDays == offsetDays) return
    filterState.value = filterState.value.copy(dateOffsetDays = offsetDays)
    loadMatches(showLoading = true)
  }

  fun toggleLiveOnly() {
    filterState.value = filterState.value.copy(liveOnly = !filterState.value.liveOnly)
  }

  fun updateSearchQuery(query: String) {
    filterState.value = filterState.value.copy(searchQuery = query)
  }

  fun refresh() {
    loadMatches(showLoading = false, silent = false)
  }

  fun toggleFavorite(match: MatchSummary) {
    viewModelScope.launch {
      repository.toggleFavoriteMatch(match, match.isFavorite)
    }
  }

  private fun loadMatches(showLoading: Boolean, silent: Boolean = false) {
    viewModelScope.launch {
      if (showLoading) {
        rawMatchesState.value = UiState.Loading
      } else if (!silent) {
        refreshingState.value = true
      }

      val f = filterState.value
      val result = repository.fetchMatches(f.selectedLeagueSlug, f.dateOffsetDays)
      result
        .onSuccess { matches ->
          rawMatchesState.value = UiState.Success(matches)
        }
        .onFailure {
          if (showLoading || rawMatchesState.value !is UiState.Success) {
            rawMatchesState.value = UiState.Error("تعذر تحميل بيانات المباريات. تأكد من الاتصال بالإنترنت وأعد المحاولة.")
          }
        }

      refreshingState.value = false
    }
  }

  companion object {
    fun factory(repository: MatchesRepository, prefs: UserPreferences) =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          MatchesViewModel(repository, prefs) as T
      }
  }
}
