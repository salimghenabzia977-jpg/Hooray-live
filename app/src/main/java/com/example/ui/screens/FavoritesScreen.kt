package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MatchSummary
import com.example.data.model.StreamChannel
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MatchCard

@Composable
fun FavoritesScreen(
  favoriteMatches: List<MatchSummary>,
  favoriteChannels: List<StreamChannel>,
  onMatchClick: (MatchSummary) -> Unit,
  onRemoveFavoriteMatch: (MatchSummary) -> Unit,
  onPlayChannel: (title: String, url: String) -> Unit,
  onToggleChannelFavorite: (StreamChannel) -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs =
    listOf(
      "${stringResource(R.string.tab_fav_matches)} (${favoriteMatches.size})",
      "${stringResource(R.string.tab_fav_channels)} (${favoriteChannels.size})",
    )

  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Text(
      text = stringResource(R.string.nav_favorites),
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.ExtraBold,
      color = MaterialTheme.colorScheme.onBackground,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
    )

    PrimaryTabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.background,
      contentColor = MaterialTheme.colorScheme.primary,
    ) {
      tabs.forEachIndexed { index, label ->
        Tab(
          selected = selectedTab == index,
          onClick = { selectedTab = index },
          text = { Text(label, fontWeight = FontWeight.SemiBold) },
          modifier = Modifier.testTag("favorites_tab_$index"),
        )
      }
    }

    when (selectedTab) {
      0 -> {
        if (favoriteMatches.isEmpty()) {
          EmptyStateView(
            title = stringResource(R.string.empty_favorites_title),
            subtitle = stringResource(R.string.empty_favorites_subtitle),
            modifier = Modifier.weight(1f),
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            items(favoriteMatches, key = { it.eventId }) { match ->
              MatchCard(
                match = match,
                onClick = { onMatchClick(match) },
                onFavoriteToggle = { onRemoveFavoriteMatch(match) },
              )
            }
          }
        }
      }

      1 -> {
        if (favoriteChannels.isEmpty()) {
          EmptyStateView(
            title = stringResource(R.string.empty_favorites_title),
            subtitle = stringResource(R.string.empty_favorites_subtitle),
            modifier = Modifier.weight(1f),
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            items(favoriteChannels, key = { it.id }) { channel ->
              ChannelRowCard(
                channel = channel,
                onPlay = { onPlayChannel(channel.name, channel.streamUrl) },
                onFavoriteToggle = { onToggleChannelFavorite(channel) },
                onDelete = null,
              )
            }
          }
        }
      }
    }
  }
}
