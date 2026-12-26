package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MatchStatus
import com.example.data.model.MatchSummary

@Composable
fun LivePulseBadge(
  label: String,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "live_pulse")
  val pulseAlpha by
    transition.animateFloat(
      initialValue = 1f,
      targetValue = 0.25f,
      animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
      label = "pulse_alpha",
    )

  Surface(
    shape = RoundedCornerShape(999.dp),
    color = MaterialTheme.colorScheme.errorContainer,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(7.dp)
            .alpha(pulseAlpha)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.error)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onErrorContainer,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun TeamLogo(
  logoUrl: String?,
  teamName: String,
  size: Dp = 36.dp,
  modifier: Modifier = Modifier,
) {
  val initials =
    remember(teamName) {
      teamName.trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") {
        it.first().uppercase()
      }.ifBlank { "FC" }
    }

  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
    contentAlignment = Alignment.Center,
  ) {
    if (!logoUrl.isNullOrBlank()) {
      AsyncImage(
        model = logoUrl,
        contentDescription = stringResource(R.string.cd_team_logo),
        modifier = Modifier.size(size * 0.78f),
        contentScale = ContentScale.Fit,
      )
    } else {
      Text(
        text = initials,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun MatchCard(
  match: MatchSummary,
  onClick: () -> Unit,
  onFavoriteToggle: () -> Unit,
  onWatchClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val isLive = match.status == MatchStatus.LIVE || match.status == MatchStatus.HALFTIME
  val border =
    if (isLive) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
    else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = border,
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("match_card_${match.eventId}"),
  ) {
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
      // Top row: League + status pill + favorite button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = match.leagueNameAr,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        when (match.status) {
          MatchStatus.LIVE -> LivePulseBadge(label = match.clockDisplay.ifBlank { stringResource(R.string.status_live) })
          MatchStatus.HALFTIME -> LivePulseBadge(label = stringResource(R.string.status_halftime))
          MatchStatus.FINISHED -> {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
              Text(
                text = stringResource(R.string.status_finished),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
          MatchStatus.POSTPONED -> {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Text(
                text = stringResource(R.string.status_postponed),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
          MatchStatus.UPCOMING -> {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = match.kickoffTimeDisplay,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
        }
        IconButton(
          onClick = onFavoriteToggle,
          modifier = Modifier.testTag("fav_match_button_${match.eventId}"),
        ) {
          Icon(
            imageVector = if (match.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
            contentDescription =
              stringResource(if (match.isFavorite) R.string.action_unfavorite else R.string.action_favorite),
            tint = if (match.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Spacer(Modifier.height(6.dp))

      // Scoreboard row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Home team
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          TeamLogo(logoUrl = match.homeLogoUrl, teamName = match.homeTeam, size = 40.dp)
          Spacer(Modifier.height(6.dp))
          Text(
            text = match.homeTeam,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        // Score / VS center
        Column(
          modifier = Modifier.width(88.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          if (match.status == MatchStatus.UPCOMING) {
            Text(
              text = match.kickoffTimeDisplay,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.ExtraBold,
            )
            Text(
              text = stringResource(R.string.status_upcoming),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = match.homeScore,
                style = MaterialTheme.typography.headlineMedium,
                color = if (isLive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold,
              )
              Text(
                text = "-",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = match.awayScore,
                style = MaterialTheme.typography.headlineMedium,
                color = if (isLive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold,
              )
            }
          }
        }

        // Away team
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          TeamLogo(logoUrl = match.awayLogoUrl, teamName = match.awayTeam, size = 40.dp)
          Spacer(Modifier.height(6.dp))
          Text(
            text = match.awayTeam,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // Broadcast info or quick Watch chip
      if (!match.broadcastLabel.isNullOrBlank() || (isLive && onWatchClick != null)) {
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          if (!match.broadcastLabel.isNullOrBlank()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Rounded.Tv,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = match.broadcastLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          } else {
            Spacer(Modifier.weight(1f))
          }

          if (isLive && onWatchClick != null) {
            Surface(
              onClick = onWatchClick,
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.testTag("watch_match_chip_${match.eventId}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PlayCircle,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "بث مباشر",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun EmptyStateView(
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val previewPainter =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_empty_matches) else null

  Column(
    modifier = modifier.fillMaxWidth().padding(28.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    AsyncImage(
      model = R.drawable.img_empty_matches,
      contentDescription = stringResource(R.string.cd_empty_illustration),
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier =
        Modifier
          .fillMaxWidth(0.72f)
          .aspectRatio(4f / 3f)
          .clip(RoundedCornerShape(22.dp)),
    )
    Spacer(Modifier.height(18.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(6.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    if (actionLabel != null && onAction != null) {
      Spacer(Modifier.height(16.dp))
      Button(onClick = onAction, modifier = Modifier.testTag("empty_state_action_button")) {
        Text(actionLabel)
      }
    }
  }
}

@Composable
fun QuickStreamDialog(
  initialTitle: String = "",
  onDismiss: () -> Unit,
  onPlay: (title: String, url: String) -> Unit,
) {
  var title by remember { mutableStateOf(initialTitle) }
  var url by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.dialog_quick_stream_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(stringResource(R.string.dialog_channel_name)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("quick_stream_title_input"),
        )
        OutlinedTextField(
          value = url,
          onValueChange = {
            url = it
            errorText = null
          },
          label = { Text(stringResource(R.string.dialog_channel_url)) },
          singleLine = true,
          isError = errorText != null,
          supportingText = {
            if (errorText != null) {
              Text(errorText.orEmpty(), color = MaterialTheme.colorScheme.error)
            }
          },
          modifier = Modifier.fillMaxWidth().testTag("quick_stream_url_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (!url.trim().startsWith("https://", ignoreCase = true)) {
            errorText = "يرجى إدخال رابط يبدأ بـ https://"
          } else {
            onPlay(title.trim().ifBlank { "بث مباشر" }, url.trim())
          }
        },
        modifier = Modifier.testTag("quick_stream_confirm_button"),
      ) {
        Text(stringResource(R.string.action_play))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}

@Composable
fun AddChannelDialog(
  onDismiss: () -> Unit,
  onSave: (name: String, url: String, category: String) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var url by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("رياضة") }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.dialog_add_channel_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(stringResource(R.string.dialog_channel_name)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("add_channel_name_input"),
        )
        OutlinedTextField(
          value = url,
          onValueChange = {
            url = it
            errorText = null
          },
          label = { Text(stringResource(R.string.dialog_channel_url)) },
          singleLine = true,
          isError = errorText != null,
          supportingText = {
            if (errorText != null) {
              Text(errorText.orEmpty(), color = MaterialTheme.colorScheme.error)
            }
          },
          modifier = Modifier.fillMaxWidth().testTag("add_channel_url_input"),
        )
        OutlinedTextField(
          value = category,
          onValueChange = { category = it },
          label = { Text(stringResource(R.string.dialog_channel_category)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("add_channel_category_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (!url.trim().startsWith("https://", ignoreCase = true)) {
            errorText = "يرجى إدخال رابط يبدأ بـ https://"
          } else {
            onSave(name.trim(), url.trim(), category.trim())
          }
        },
        modifier = Modifier.testTag("add_channel_save_button"),
      ) {
        Text(stringResource(R.string.action_save))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}

@Composable
fun ImportM3uDialog(
  onDismiss: () -> Unit,
  onImport: (url: String) -> Unit,
) {
  var url by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.dialog_import_m3u_title)) },
    text = {
      OutlinedTextField(
        value = url,
        onValueChange = {
          url = it
          errorText = null
        },
        label = { Text(stringResource(R.string.dialog_import_m3u_hint)) },
        singleLine = true,
        isError = errorText != null,
        supportingText = {
          if (errorText != null) {
            Text(errorText.orEmpty(), color = MaterialTheme.colorScheme.error)
          }
        },
        modifier = Modifier.fillMaxWidth().testTag("import_m3u_url_input"),
      )
    },
    confirmButton = {
      Button(
        onClick = {
          if (!url.trim().startsWith("https://", ignoreCase = true)) {
            errorText = "يرجى إدخال رابط يبدأ بـ https://"
          } else {
            onImport(url.trim())
          }
        },
        modifier = Modifier.testTag("import_m3u_confirm_button"),
      ) {
        Text(stringResource(R.string.action_import_m3u))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
    },
  )
}

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
fun QuickLiveChannelsSheet(
  matchTitle: String,
  channels: List<com.example.data.model.StreamChannel>,
  onDismiss: () -> Unit,
  onSelectChannel: (title: String, url: String) -> Unit,
  onCustomUrlClick: () -> Unit,
) {
  androidx.compose.material3.ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "اختر قناة للبث المباشر",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = matchTitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        TextButton(
          onClick = onCustomUrlClick,
          modifier = Modifier.testTag("sheet_custom_url_button"),
        ) {
          Text("رابط مخصص")
        }
      }

      Text(
        text = "قنوات مجانية مفتوحة تعمل مباشرة بنقرة واحدة بدون إدخال رابط:",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
      )

      if (channels.isEmpty()) {
        Text(
          text = "جاري تجهيز القنوات المفتوحة… يمكنك فتح رابط مخصص أو المحاولة بعد لحظة.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = 16.dp),
        )
      } else {
        androidx.compose.foundation.lazy.LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().height(300.dp),
        ) {
          items(
            count = channels.size,
            key = { idx -> "${channels[idx].id}_${channels[idx].streamUrl}" },
          ) { idx ->
            val ch = channels[idx]
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onSelectChannel(ch.name, ch.streamUrl) }
                  .testTag("sheet_channel_item_$idx"),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(40.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  if (!ch.logoUrl.isNullOrBlank()) {
                    AsyncImage(
                      model = ch.logoUrl,
                      contentDescription = ch.name,
                      contentScale = ContentScale.Fit,
                      modifier = Modifier.size(30.dp),
                    )
                  } else {
                    Icon(
                      imageVector = Icons.Rounded.Tv,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = ch.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = ch.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                LivePulseBadge(label = "مباشر")
              }
            }
          }
        }
      }
    }
  }
}
