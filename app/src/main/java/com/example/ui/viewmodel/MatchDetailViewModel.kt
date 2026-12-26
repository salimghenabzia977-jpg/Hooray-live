package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.MatchDetail
import com.example.data.model.UiState
import com.example.data.repository.MatchesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MatchDetailViewModel(
  private val repository: MatchesRepository,
  private val leagueSlug: String,
  private val eventId: String,
) : ViewModel() {

  private val rawDetail = MutableStateFlow<UiState<MatchDetail>>(UiState.Loading)

  val uiState: StateFlow<UiState<MatchDetail>> =
    combine(rawDetail, repository.favoriteIdsFlow) { state, favIds ->
      when (state) {
        is UiState.Success -> {
          val updated = state.data.copy(
            summary = state.data.summary.copy(isFavorite = favIds.contains(eventId))
          )
          UiState.Success(updated)
        }
        else -> state
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = UiState.Loading,
    )

  init {
    loadDetail()
  }

  fun loadDetail() {
    viewModelScope.launch {
      rawDetail.value = UiState.Loading
      repository.fetchMatchDetail(leagueSlug, eventId)
        .onSuccess { rawDetail.value = UiState.Success(it) }
        .onFailure {
          rawDetail.value = UiState.Error("تعذر تحميل تفاصيل المباراة. يرجى المحاولة مجدداً.")
        }
    }
  }

  fun toggleFavorite() {
    val current = (uiState.value as? UiState.Success)?.data?.summary ?: return
    viewModelScope.launch {
      repository.toggleFavoriteMatch(current, current.isFavorite)
    }
  }

  companion object {
    fun factory(repository: MatchesRepository, leagueSlug: String, eventId: String) =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          MatchDetailViewModel(repository, leagueSlug, eventId) as T
      }
  }
}
