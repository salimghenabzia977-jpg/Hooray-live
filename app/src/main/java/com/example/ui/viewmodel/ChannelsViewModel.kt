package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.MatchSummary
import com.example.data.model.StreamChannel
import com.example.data.model.UiState
import com.example.data.repository.MatchesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LiveFeedCategory(val labelAr: String, val playlistUrl: String?) {
  SPORTS("رياضة مفتوحة", "https://iptv-org.github.io/iptv/categories/sports.m3u"),
  ARABIC("قنوات عربية", "https://iptv-org.github.io/iptv/languages/ara.m3u"),
  NEWS("أخبار", "https://iptv-org.github.io/iptv/categories/news.m3u"),
  MY_CHANNELS("قنواتي", null),
}

class ChannelsViewModel(
  private val repository: MatchesRepository,
) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  val queryFlow: StateFlow<String> = searchQuery.asStateFlow()

  private val selectedCategory = MutableStateFlow(LiveFeedCategory.SPORTS)
  val selectedCategoryFlow: StateFlow<LiveFeedCategory> = selectedCategory.asStateFlow()

  private val catalogCache = mutableMapOf<LiveFeedCategory, List<StreamChannel>>()
  private val catalogUiState = MutableStateFlow<UiState<List<StreamChannel>>>(UiState.Loading)

  private val feedbackMessage = MutableStateFlow<String?>(null)
  val feedback: StateFlow<String?> = feedbackMessage.asStateFlow()

  private val isImporting = MutableStateFlow(false)
  val importing: StateFlow<Boolean> = isImporting.asStateFlow()

  val channelsState: StateFlow<List<StreamChannel>> =
    combine(repository.channelsFlow, searchQuery) { channels, q ->
      if (q.isBlank()) {
        channels
      } else {
        channels.filter {
          it.name.contains(q, ignoreCase = true) || it.category.contains(q, ignoreCase = true)
        }
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val activeCatalogState: StateFlow<UiState<List<StreamChannel>>> =
    combine(catalogUiState, repository.favoriteChannelsFlow, searchQuery) { state, favs, q ->
      val favUrls = favs.map { it.streamUrl }.toSet()
      when (state) {
        is UiState.Success -> {
          val enriched =
            state.data
              .map { it.copy(isFavorite = favUrls.contains(it.streamUrl)) }
              .filter { ch ->
                q.isBlank() ||
                  ch.name.contains(q, ignoreCase = true) ||
                  ch.category.contains(q, ignoreCase = true)
              }
          UiState.Success(enriched)
        }
        else -> state
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

  val quickLiveChannels: StateFlow<List<StreamChannel>> =
    combine(catalogUiState, repository.channelsFlow) { catState, localChannels ->
      val catSports =
        catalogCache[LiveFeedCategory.SPORTS]
          ?: (catState as? UiState.Success)?.data
          ?: emptyList()
      (catSports.take(15) + localChannels.take(5)).distinctBy { it.streamUrl }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val favoriteChannels: StateFlow<List<StreamChannel>> =
    repository.favoriteChannelsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val favoriteMatches: StateFlow<List<MatchSummary>> =
    repository.favoriteMatchesFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  init {
    viewModelScope.launch {
      repository.ensureDemoStreamsSeeded()
    }
    loadCategory(LiveFeedCategory.SPORTS, forceRefresh = false)
  }

  fun selectCategory(category: LiveFeedCategory) {
    selectedCategory.value = category
    if (category != LiveFeedCategory.MY_CHANNELS) {
      loadCategory(category, forceRefresh = false)
    }
  }

  fun refreshActiveCategory() {
    val current = selectedCategory.value
    if (current != LiveFeedCategory.MY_CHANNELS) {
      loadCategory(current, forceRefresh = true)
    }
  }

  private fun loadCategory(category: LiveFeedCategory, forceRefresh: Boolean) {
    val url = category.playlistUrl ?: return
    val cached = catalogCache[category]
    if (!forceRefresh && !cached.isNullOrEmpty()) {
      catalogUiState.value = UiState.Success(cached)
      return
    }
    viewModelScope.launch {
      catalogUiState.value = UiState.Loading
      repository.fetchPublicLiveChannels(url, category.labelAr)
        .onSuccess { list ->
          catalogCache[category] = list
          if (selectedCategory.value == category) {
            catalogUiState.value = UiState.Success(list)
          }
        }
        .onFailure {
          if (selectedCategory.value == category) {
            catalogUiState.value =
              UiState.Error("تعذر تحميل القنوات المفتوحة حالياً. تأكد من الاتصال بالإنترنت وأعد المحاولة.")
          }
        }
    }
  }

  fun updateSearch(query: String) {
    searchQuery.value = query
  }

  fun addChannel(name: String, url: String, category: String) {
    viewModelScope.launch {
      repository.addChannel(name, url, category)
        .onSuccess { feedbackMessage.value = "تمت إضافة القناة بنجاح" }
        .onFailure { feedbackMessage.value = it.message ?: "تعذر إضافة القناة" }
    }
  }

  fun importM3u(url: String) {
    viewModelScope.launch {
      isImporting.value = true
      repository.importM3uFromUrl(url)
        .onSuccess { count ->
          selectedCategory.value = LiveFeedCategory.MY_CHANNELS
          feedbackMessage.value = "تم استيراد $count قناة بنجاح"
        }
        .onFailure { feedbackMessage.value = it.message ?: "تعذر استيراد قائمة M3U" }
      isImporting.value = false
    }
  }

  fun toggleChannelFavorite(channel: StreamChannel) {
    viewModelScope.launch {
      repository.toggleChannelFavorite(channel)
      if (channel.isLiveCatalog) {
        feedbackMessage.value =
          if (channel.isFavorite) "تمت الإزالة من المفضلة" else "تم حفظ القناة في المفضلة"
      }
    }
  }

  fun deleteChannel(channel: StreamChannel) {
    viewModelScope.launch {
      repository.deleteChannel(channel.id)
      feedbackMessage.value = "تم حذف القناة"
    }
  }

  fun toggleMatchFavorite(match: MatchSummary) {
    viewModelScope.launch {
      repository.toggleFavoriteMatch(match, true)
    }
  }

  fun clearFeedback() {
    feedbackMessage.value = null
  }

  companion object {
    fun factory(repository: MatchesRepository) =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          ChannelsViewModel(repository) as T
      }
  }
}
