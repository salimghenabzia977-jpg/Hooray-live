package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.model.StreamChannel
import com.example.data.model.UiState
import com.example.ui.components.AddChannelDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ImportM3uDialog
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.QuickStreamDialog
import com.example.ui.viewmodel.LiveFeedCategory

@Composable
fun ChannelsScreen(
  selectedCategory: LiveFeedCategory,
  catalogState: UiState<List<StreamChannel>>,
  savedChannels: List<StreamChannel>,
  searchQuery: String,
  isImporting: Boolean,
  onSelectCategory: (LiveFeedCategory) -> Unit,
  onRefreshCatalog: () -> Unit,
  onSearchChange: (String) -> Unit,
  onPlayChannel: (title: String, url: String) -> Unit,
  onAddChannel: (name: String, url: String, category: String) -> Unit,
  onImportM3u: (url: String) -> Unit,
  onToggleFavorite: (StreamChannel) -> Unit,
  onDeleteChannel: (StreamChannel) -> Unit,
) {
  var showAddDialog by remember { mutableStateOf(false) }
  var showImportDialog by remember { mutableStateOf(false) }
  var showQuickDialog by remember { mutableStateOf(false) }

  val demoChannels = remember(savedChannels) { savedChannels.filter { it.isDemo } }
  val userChannels = remember(savedChannels) { savedChannels.filter { !it.isDemo } }
  val previewPainter =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_live_studio_banner) else null

  LazyColumn(
    contentPadding = PaddingValues(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
  ) {
    // Studio Hero Banner
    item(key = "hero") {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .aspectRatio(16f / 8.5f)
            .clip(RoundedCornerShape(24.dp))
      ) {
        AsyncImage(
          model = R.drawable.img_live_studio_banner,
          contentDescription = stringResource(R.string.cd_broadcast_banner),
          placeholder = previewPainter,
          error = previewPainter,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color(0xFF0A1014).copy(alpha = 0.30f),
                      Color(0xFF0A1014).copy(alpha = 0.90f),
                    )
                )
              )
        )
        Column(
          modifier = Modifier.fillMaxSize().padding(18.dp),
          verticalArrangement = Arrangement.Bottom,
        ) {
          LivePulseBadge(label = "بث مباشر بدون رابط")
          Spacer(Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.channels_hero_title),
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
          )
          Text(
            text = "اختر أي قناة مفتوحة للتشغيل فوراً بنقرة واحدة",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.84f),
          )
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { showQuickDialog = true },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.testTag("channels_quick_play_button"),
            ) {
              Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(5.dp))
              Text(stringResource(R.string.action_open_stream), style = MaterialTheme.typography.labelMedium)
            }
            FilledTonalButton(
              onClick = { showAddDialog = true },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.testTag("channels_add_button"),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(stringResource(R.string.action_add_channel), style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }

    // Category Selector Chips
    item(key = "categories") {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(LiveFeedCategory.entries, key = { it.name }) { category ->
          val selected = category == selectedCategory
          FilterChip(
            selected = selected,
            onClick = { onSelectCategory(category) },
            label = { Text(category.labelAr) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
            modifier = Modifier.testTag("channel_cat_${category.name}"),
          )
        }
      }
    }

    // Search + Refresh + M3U Import row
    item(key = "controls") {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = onSearchChange,
          placeholder = { Text(stringResource(R.string.search_channels_hint)) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
          modifier = Modifier.weight(1f).testTag("channels_search_input"),
        )
        if (selectedCategory != LiveFeedCategory.MY_CHANNELS) {
          IconButton(
            onClick = onRefreshCatalog,
            modifier = Modifier.testTag("channels_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.action_refresh),
            )
          }
        }
        Surface(
          onClick = { if (!isImporting) showImportDialog = true },
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
          modifier = Modifier.height(54.dp).testTag("channels_import_m3u_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            if (isImporting) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
              Icon(
                imageVector = Icons.Rounded.CloudDownload,
                contentDescription = stringResource(R.string.action_import_m3u),
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
            Text(
              text = "M3U",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      }
    }

    // Notice pill
    item(key = "notice") {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.padding(horizontal = 16.dp),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp).padding(top = 2.dp),
          )
          Text(
            text = "القنوات المفتوحة تأتي من دليل iptv-org العام للمحطات المجانية ولا تتضمن قنوات مشفرة أو مدفوعة.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Category Content
    if (selectedCategory == LiveFeedCategory.MY_CHANNELS) {
      if (userChannels.isEmpty()) {
        item(key = "saved_empty") {
          EmptyStateView(
            title = stringResource(R.string.empty_channels_title),
            subtitle = stringResource(R.string.empty_channels_subtitle),
            actionLabel = stringResource(R.string.action_add_channel),
            onAction = { showAddDialog = true },
          )
        }
      } else {
        items(userChannels, key = { it.id }) { channel ->
          ChannelRowCard(
            channel = channel,
            onPlay = { onPlayChannel(channel.name, channel.streamUrl) },
            onFavoriteToggle = { onToggleFavorite(channel) },
            onDelete = { onDeleteChannel(channel) },
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }

      if (demoChannels.isNotEmpty()) {
        item(key = "demo_header") {
          Text(
            text = stringResource(R.string.channels_demo_section),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
          )
        }
        items(demoChannels, key = { "demo_${it.id}" }) { channel ->
          ChannelRowCard(
            channel = channel,
            onPlay = { onPlayChannel(channel.name, channel.streamUrl) },
            onFavoriteToggle = { onToggleFavorite(channel) },
            onDelete = null,
            modifier = Modifier.padding(horizontal = 16.dp),
          )
        }
      }
    } else {
      when (catalogState) {
        is UiState.Loading -> {
          item(key = "catalog_loading") {
            Box(
              modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                Text(
                  text = "جاري جلب القنوات المباشرة المفتوحة…",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        is UiState.Error -> {
          item(key = "catalog_error") {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  imageVector = Icons.Rounded.ErrorOutline,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(38.dp),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                  text = catalogState.message,
                  style = MaterialTheme.typography.bodyMedium,
                  textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                Button(onClick = onRefreshCatalog) {
                  Text(stringResource(R.string.action_retry))
                }
              }
            }
          }
        }

        is UiState.Success -> {
          val list = catalogState.data
          if (list.isEmpty()) {
            item(key = "catalog_empty") {
              EmptyStateView(
                title = "لا توجد قنوات مطابقة",
                subtitle = "جرّب البحث باسم آخر أو اختيار تصنيف مختلف",
              )
            }
          } else {
            item(key = "catalog_count") {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = selectedCategory.labelAr,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = "${list.size} قناة",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            items(list, key = { "${it.id}_${it.streamUrl}" }) { channel ->
              ChannelRowCard(
                channel = channel,
                onPlay = { onPlayChannel(channel.name, channel.streamUrl) },
                onFavoriteToggle = { onToggleFavorite(channel) },
                onDelete = null,
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          }
        }
      }
    }
  }

  if (showAddDialog) {
    AddChannelDialog(
      onDismiss = { showAddDialog = false },
      onSave = { name, url, category ->
        onAddChannel(name, url, category)
        showAddDialog = false
      },
    )
  }
  if (showImportDialog) {
    ImportM3uDialog(
      onDismiss = { showImportDialog = false },
      onImport = { url ->
        onImportM3u(url)
        showImportDialog = false
      },
    )
  }
  if (showQuickDialog) {
    QuickStreamDialog(
      onDismiss = { showQuickDialog = false },
      onPlay = { title, url ->
        showQuickDialog = false
        onPlayChannel(title, url)
      },
    )
  }
}

@Composable
fun ChannelRowCard(
  channel: StreamChannel,
  onPlay: () -> Unit,
  onFavoriteToggle: () -> Unit,
  onDelete: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onPlay)
        .testTag("channel_card_${channel.id}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(
              if (channel.isDemo) MaterialTheme.colorScheme.secondaryContainer
              else MaterialTheme.colorScheme.surfaceContainerHighest
            ),
        contentAlignment = Alignment.Center,
      ) {
        if (!channel.logoUrl.isNullOrBlank()) {
          AsyncImage(
            model = channel.logoUrl,
            contentDescription = channel.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(34.dp),
          )
        } else {
          Icon(
            imageVector = if (channel.isDemo) Icons.Rounded.PlayArrow else Icons.Rounded.Tv,
            contentDescription = null,
            tint =
              if (channel.isDemo) MaterialTheme.colorScheme.onSecondaryContainer
              else MaterialTheme.colorScheme.primary,
          )
        }
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = channel.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (channel.isDemo) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Text(
                text = "تجريبي",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          } else if (channel.isLiveCatalog) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = MaterialTheme.colorScheme.errorContainer,
            ) {
              Text(
                text = "مباشر",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
        Text(
          text = channel.category,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(
        onClick = onFavoriteToggle,
        modifier = Modifier.testTag("fav_channel_button_${channel.id}"),
      ) {
        Icon(
          imageVector = if (channel.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
          contentDescription = stringResource(R.string.action_favorite),
          tint =
            if (channel.isFavorite) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (onDelete != null) {
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("delete_channel_button_${channel.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = stringResource(R.string.action_delete),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
