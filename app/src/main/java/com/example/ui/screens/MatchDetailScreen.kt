package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.EventType
import com.example.data.model.LineupPlayer
import com.example.data.model.MatchDetail
import com.example.data.model.MatchEvent
import com.example.data.model.MatchStatus
import com.example.data.model.StatComparison
import com.example.data.model.TeamSide
import com.example.data.model.UiState
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.TeamLogo

@Composable
fun MatchDetailScreen(
  uiState: UiState<MatchDetail>,
  onBack: () -> Unit,
  onRetry: () -> Unit,
  onToggleFavorite: () -> Unit,
  onWatchLive: (title: String) -> Unit,
) {
  BackHandler(onBack = onBack)

  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs =
    listOf(
      stringResource(R.string.tab_events),
      stringResource(R.string.tab_stats),
      stringResource(R.string.tab_lineups),
    )

  when (uiState) {
    is UiState.Loading -> {
      Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding(),
        contentAlignment = Alignment.Center,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
          )
        }
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
    }

    is UiState.Error -> {
      Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding(),
        contentAlignment = Alignment.Center,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
          Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(44.dp),
          )
          Spacer(Modifier.height(12.dp))
          Text(uiState.message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
          Spacer(Modifier.height(16.dp))
          Button(onClick = onRetry, modifier = Modifier.testTag("detail_retry_button")) {
            Text(stringResource(R.string.action_retry))
          }
        }
      }
    }

    is UiState.Success -> {
      val detail = uiState.data
      val summary = detail.summary
      val previewPainter =
        if (LocalInspectionMode.current) painterResource(R.drawable.img_stadium_hero) else null

      LazyColumn(
        contentPadding = PaddingValues(bottom = 32.dp),
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
      ) {
        // Stadium Hero Header
        item(key = "header") {
          Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
              model = R.drawable.img_stadium_hero,
              contentDescription = stringResource(R.string.cd_stadium_backdrop),
              placeholder = previewPainter,
              error = previewPainter,
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize(),
            )
            Box(
              modifier =
                Modifier
                  .matchParentSize()
                  .background(
                    Brush.verticalGradient(
                      colors =
                        listOf(
                          Color(0xFF0A1014).copy(alpha = 0.65f),
                          Color(0xFF0A1014).copy(alpha = 0.85f),
                          MaterialTheme.colorScheme.background,
                        )
                    )
                  )
            )
            Column(
              modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(bottom = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = Color.White,
                  )
                }
                Text(
                  text = summary.leagueNameAr,
                  style = MaterialTheme.typography.titleSmall,
                  color = Color.White.copy(alpha = 0.92f),
                  textAlign = TextAlign.Center,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = onToggleFavorite,
                  modifier = Modifier.testTag("detail_favorite_button"),
                ) {
                  Icon(
                    imageVector = if (summary.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = stringResource(R.string.action_favorite),
                    tint = if (summary.isFavorite) MaterialTheme.colorScheme.secondary else Color.White,
                  )
                }
              }

              Spacer(Modifier.height(8.dp))

              // Scoreboard
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  TeamLogo(logoUrl = summary.homeLogoUrl, teamName = summary.homeTeam, size = 60.dp)
                  Spacer(Modifier.height(8.dp))
                  Text(
                    text = summary.homeTeam,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                  )
                }

                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.padding(horizontal = 12.dp),
                ) {
                  if (summary.status == MatchStatus.UPCOMING) {
                    Text(
                      text = summary.kickoffTimeDisplay,
                      style = MaterialTheme.typography.displaySmall,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.ExtraBold,
                    )
                  } else {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      Text(
                        text = summary.homeScore,
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                      )
                      Text(
                        text = "-",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                      Text(
                        text = summary.awayScore,
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                      )
                    }
                  }
                  Spacer(Modifier.height(6.dp))
                  if (summary.status == MatchStatus.LIVE || summary.status == MatchStatus.HALFTIME) {
                    LivePulseBadge(label = summary.clockDisplay)
                  } else {
                    Text(
                      text = summary.clockDisplay.ifBlank { stringResource(R.string.status_upcoming) },
                      style = MaterialTheme.typography.labelMedium,
                      color = Color.White.copy(alpha = 0.8f),
                    )
                  }
                }

                Column(
                  modifier = Modifier.weight(1f),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  TeamLogo(logoUrl = summary.awayLogoUrl, teamName = summary.awayTeam, size = 60.dp)
                  Spacer(Modifier.height(8.dp))
                  Text(
                    text = summary.awayTeam,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                  )
                }
              }

              // Venue & Referee pills
              if (!summary.venueName.isNullOrBlank() || !detail.referee.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                Row(
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                  summary.venueName?.let { venue ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                      Text(venue, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                  }
                  detail.referee?.let { ref ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                      Text(ref, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                  }
                }
              }

              Spacer(Modifier.height(16.dp))

              // Primary Watch + Refresh actions
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 20.dp),
              ) {
                Button(
                  onClick = { onWatchLive("${summary.homeTeam} ضد ${summary.awayTeam}") },
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.weight(1f).height(48.dp).testTag("detail_watch_button"),
                ) {
                  Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                  Spacer(Modifier.width(6.dp))
                  Text(stringResource(R.string.action_watch_live))
                }
                FilledTonalIconButton(
                  onClick = onRetry,
                  modifier = Modifier.size(48.dp).testTag("detail_refresh_button"),
                ) {
                  Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.action_refresh))
                }
              }
            }
          }
        }

        // Tabs
        item(key = "tabs") {
          PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
          ) {
            tabs.forEachIndexed { index, title ->
              Tab(
                selected = selectedTab == index,
                onClick = { selectedTab = index },
                text = { Text(title, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("detail_tab_$index"),
              )
            }
          }
        }

        // Tab Content
        when (selectedTab) {
          0 -> {
            if (detail.events.isEmpty()) {
              item(key = "events_empty") {
                Text(
                  text = "لا توجد أحداث مسجلة لهذه المباراة حتى الآن",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth().padding(32.dp),
                )
              }
            } else {
              items(detail.events, key = { it.id }) { event ->
                EventTimelineRow(event = event, modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp))
              }
            }
          }

          1 -> {
            if (detail.stats.isEmpty()) {
              item(key = "stats_empty") {
                Text(
                  text = "الإحصائيات غير متوفرة حالياً",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth().padding(32.dp),
                )
              }
            } else {
              items(detail.stats, key = { it.key }) { stat ->
                StatComparisonRow(stat = stat, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
              }
            }
          }

          2 -> {
            if (detail.homeLineup.isEmpty() && detail.awayLineup.isEmpty()) {
              item(key = "lineup_empty") {
                Text(
                  text = "التشكيلة الرسمية لم تُعلن بعد",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth().padding(32.dp),
                )
              }
            } else {
              item(key = "lineups_header") {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  LineupColumn(title = summary.homeTeam, players = detail.homeLineup, modifier = Modifier.weight(1f))
                  LineupColumn(title = summary.awayTeam, players = detail.awayLineup, modifier = Modifier.weight(1f))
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
private fun EventTimelineRow(event: MatchEvent, modifier: Modifier = Modifier) {
  val iconTint =
    when (event.type) {
      EventType.GOAL, EventType.PENALTY_GOAL -> MaterialTheme.colorScheme.primary
      EventType.OWN_GOAL, EventType.RED_CARD -> MaterialTheme.colorScheme.error
      EventType.YELLOW_CARD -> MaterialTheme.colorScheme.secondary
      EventType.SUBSTITUTION -> MaterialTheme.colorScheme.tertiary
      EventType.OTHER -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
      ) {
        Text(
          text = event.minuteDisplay.ifBlank { "--" },
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = iconTint,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }

      Box(
        modifier = Modifier.size(32.dp).clip(CircleShape).background(iconTint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        when (event.type) {
          EventType.YELLOW_CARD, EventType.RED_CARD -> {
            Box(
              modifier =
                Modifier
                  .width(12.dp)
                  .height(16.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(iconTint)
            )
          }
          EventType.SUBSTITUTION -> {
            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
          }
          else -> {
            Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
          }
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = event.playerName,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            "${event.detailText} • ${if (event.teamSide == TeamSide.HOME) "المستضيف" else if (event.teamSide == TeamSide.AWAY) "الضيف" else ""}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun StatComparisonRow(stat: StatComparison, modifier: Modifier = Modifier) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stat.homeValue,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = stat.labelAr,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = stat.awayValue,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
    Spacer(Modifier.height(6.dp))
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
      Box(
        modifier =
          Modifier
            .weight(stat.homeFraction.coerceAtLeast(0.04f))
            .height(8.dp)
            .background(MaterialTheme.colorScheme.primary)
      )
      Spacer(Modifier.width(2.dp))
      Box(
        modifier =
          Modifier
            .weight((1f - stat.homeFraction).coerceAtLeast(0.04f))
            .height(8.dp)
            .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f))
      )
    }
  }
}

@Composable
private fun LineupColumn(
  title: String,
  players: List<LineupPlayer>,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      players.forEach { player ->
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = CircleShape,
            color =
              if (player.isStarter) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier.size(26.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = player.jersey.ifBlank { "-" },
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (player.isStarter) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = player.name,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (player.position.isNotBlank()) {
              Text(
                text = if (player.isStarter) player.position else "${player.position} • بديل",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}
