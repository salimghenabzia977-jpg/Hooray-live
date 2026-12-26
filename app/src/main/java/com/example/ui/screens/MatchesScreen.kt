package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MatchStatus
import com.example.data.model.MatchSummary
import com.example.data.model.SupportedLeagues
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MatchCard
import com.example.ui.components.TeamLogo
import com.example.ui.viewmodel.MatchesScreenState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
  state: MatchesScreenState,
  onSelectLeague: (String) -> Unit,
  onSelectDateOffset: (Int) -> Unit,
  onToggleLiveOnly: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onRefresh: () -> Unit,
  onMatchClick: (MatchSummary) -> Unit,
  onToggleFavorite: (MatchSummary) -> Unit,
  onWatchMatchClick: (MatchSummary) -> Unit,
) {
  var showSearch by remember { mutableStateOf(false) }

  val dateOptions =
    remember {
      listOf(-1, 0, 1, 2, 3).map { offset ->
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
        val dayNum = SimpleDateFormat("d/M", Locale.US).format(cal.time)
        val label =
          when (offset) {
            -1 -> "أمس"
            0 -> "اليوم"
            1 -> "غداً"
            else -> SimpleDateFormat("EEE", Locale("ar")).format(cal.time)
          }
        Triple(offset, label, dayNum)
      }
    }

  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    // Top Brand Header
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
          )
          if (state.liveCount > 0) {
            LivePulseBadge(label = "${state.liveCount} مباشر")
          }
        }
        Text(
          text = "نتائج ومواعيد المباريات لحظة بلحظة",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(
        onClick = {
          showSearch = !showSearch
          if (!showSearch) onSearchQueryChange("")
        },
        modifier = Modifier.testTag("matches_search_toggle"),
      ) {
        Icon(
          imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
          contentDescription = stringResource(R.string.search_matches_hint),
          tint = MaterialTheme.colorScheme.onBackground,
        )
      }
      IconButton(
        onClick = onRefresh,
        modifier = Modifier.testTag("matches_refresh_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = stringResource(R.string.action_refresh),
          tint = MaterialTheme.colorScheme.onBackground,
        )
      }
    }

    // Search Input
    AnimatedVisibility(visible = showSearch) {
      OutlinedTextField(
        value = state.filter.searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = { Text(stringResource(R.string.search_matches_hint)) },
        singleLine = true,
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
          ),
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("matches_search_input"),
      )
    }

    PullToRefreshBox(
      isRefreshing = state.isRefreshing,
      onRefresh = onRefresh,
      modifier = Modifier.weight(1f),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        // Featured Stadium Hero Card
        item(key = "hero") {
          FeaturedMatchHero(
            match = state.featuredMatch,
            onMatchClick = { state.featuredMatch?.let(onMatchClick) },
            onWatchClick = {
              state.featuredMatch?.let(onWatchMatchClick)
            },
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }

        // Date Selector Strip
        item(key = "dates") {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(dateOptions, key = { it.first }) { (offset, label, dayNum) ->
              val selected = state.filter.dateOffsetDays == offset
              Surface(
                onClick = { onSelectDateOffset(offset) },
                shape = RoundedCornerShape(14.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.surfaceContainer,
                border =
                  if (selected) null
                  else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("date_chip_$offset"),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color =
                      if (selected) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = dayNum,
                    style = MaterialTheme.typography.bodySmall,
                    color =
                      if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        // League + Live Filter Chips
        item(key = "leagues") {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            item(key = "live_only") {
              FilterChip(
                selected = state.filter.liveOnly,
                onClick = onToggleLiveOnly,
                label = { Text(stringResource(R.string.filter_live_only)) },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.Sensors,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.error,
                  ),
                modifier = Modifier.testTag("filter_live_only_chip"),
              )
            }
            item(key = SupportedLeagues.ALL.slug) {
              FilterChip(
                selected = state.filter.selectedLeagueSlug == SupportedLeagues.ALL.slug,
                onClick = { onSelectLeague(SupportedLeagues.ALL.slug) },
                label = { Text(SupportedLeagues.ALL.shortNameAr) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  ),
                modifier = Modifier.testTag("league_chip_all"),
              )
            }
            items(SupportedLeagues.leagues, key = { it.slug }) { league ->
              FilterChip(
                selected = state.filter.selectedLeagueSlug == league.slug,
                onClick = { onSelectLeague(league.slug) },
                label = { Text(league.shortNameAr) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  ),
                modifier = Modifier.testTag("league_chip_${league.slug}"),
              )
            }
          }
        }

        // Content States
        when (val ui = state.uiState) {
          is UiState.Loading -> {
            item(key = "loading") {
              Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                  Spacer(Modifier.height(12.dp))
                  Text(
                    text = "جاري تحميل المباريات المباشرة…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          is UiState.Error -> {
            item(key = "error") {
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
              ) {
                Column(
                  modifier = Modifier.padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(40.dp),
                  )
                  Spacer(Modifier.height(10.dp))
                  Text(
                    text = ui.message,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Spacer(Modifier.height(16.dp))
                  Button(onClick = onRefresh, modifier = Modifier.testTag("matches_retry_button")) {
                    Text(stringResource(R.string.action_retry))
                  }
                }
              }
            }
          }

          is UiState.Success -> {
            val matches = ui.data
            if (matches.isEmpty()) {
              item(key = "empty") {
                EmptyStateView(
                  title =
                    stringResource(
                      if (state.filter.liveOnly) R.string.empty_live_title
                      else R.string.empty_matches_title
                    ),
                  subtitle =
                    stringResource(
                      if (state.filter.liveOnly) R.string.empty_live_subtitle
                      else R.string.empty_matches_subtitle
                    ),
                  actionLabel =
                    if (state.filter.liveOnly) "عرض جميع مباريات اليوم" else null,
                  onAction = if (state.filter.liveOnly) onToggleLiveOnly else null,
                )
              }
            } else {
              val grouped = matches.groupBy { it.leagueNameAr }
              grouped.forEach { (leagueName, leagueMatches) ->
                item(key = "header_$leagueName") {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Box(
                      modifier =
                        Modifier
                          .width(4.dp)
                          .height(16.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                      text = leagueName,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onBackground,
                      modifier = Modifier.weight(1f),
                    )
                    Text(
                      text = "${leagueMatches.size}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                items(leagueMatches, key = { "${it.leagueSlug}_${it.eventId}" }) { match ->
                  MatchCard(
                    match = match,
                    onClick = { onMatchClick(match) },
                    onFavoriteToggle = { onToggleFavorite(match) },
                    onWatchClick = { onWatchMatchClick(match) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FeaturedMatchHero(
  match: MatchSummary?,
  onMatchClick: () -> Unit,
  onWatchClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val previewPainter =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_stadium_hero) else null

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .clip(RoundedCornerShape(24.dp))
        .clickable(enabled = match != null, onClick = onMatchClick)
        .testTag("featured_match_hero")
  ) {
    AsyncImage(
      model = R.drawable.img_stadium_hero,
      contentDescription = stringResource(R.string.cd_stadium_backdrop),
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Broadcast dark gradient scrim
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color(0xFF0A1014).copy(alpha = 0.55f),
                  Color(0xFF0A1014).copy(alpha = 0.72f),
                  Color(0xFF0A1014).copy(alpha = 0.94f),
                )
            )
          )
    )

    if (match != null) {
      val isLive = match.status == MatchStatus.LIVE || match.status == MatchStatus.HALFTIME
      Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = match.leagueNameAr,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (isLive) {
            LivePulseBadge(
              label = match.clockDisplay.ifBlank { stringResource(R.string.status_live) }
            )
          } else {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
            ) {
              Text(
                text =
                  if (match.status == MatchStatus.FINISHED) stringResource(R.string.status_finished)
                  else match.kickoffTimeDisplay,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }

        // Featured Teams + Score
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            TeamLogo(logoUrl = match.homeLogoUrl, teamName = match.homeTeam, size = 46.dp)
            Spacer(Modifier.height(4.dp))
            Text(
              text = match.homeTeam,
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (match.status == MatchStatus.UPCOMING) {
              Text(
                text = "VS",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
              )
            } else {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = match.homeScore,
                  style = MaterialTheme.typography.displaySmall,
                  color = Color.White,
                  fontWeight = FontWeight.ExtraBold,
                )
                Text(
                  text = ":",
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = match.awayScore,
                  style = MaterialTheme.typography.displaySmall,
                  color = Color.White,
                  fontWeight = FontWeight.ExtraBold,
                )
              }
            }
          }

          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            TeamLogo(logoUrl = match.awayLogoUrl, teamName = match.awayTeam, size = 46.dp)
            Spacer(Modifier.height(4.dp))
            Text(
              text = match.awayTeam,
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }
        }

        // Watch CTA
        Button(
          onClick = onWatchClick,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
          modifier = Modifier.align(Alignment.CenterHorizontally).testTag("hero_watch_button"),
        ) {
          Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_watch_live),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    } else {
      Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Bottom,
      ) {
        Text(
          text = "استمتع بمتابعة المباريات المباشرة",
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
        )
        Text(
          text = "نتائج حية، إحصائيات، ومشغل بث HLS احترافي",
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.8f),
        )
      }
    }
  }
}
