package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppPreferences

@Composable
fun SettingsScreen(
  preferences: AppPreferences,
  onDarkModeChange: (Boolean) -> Unit,
  onAutoRefreshChange: (Boolean) -> Unit,
  onAutoPlayChange: (Boolean) -> Unit,
  onKeepScreenOnChange: (Boolean) -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
  ) {
    item(key = "title") {
      Text(
        text = stringResource(R.string.settings_title),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(vertical = 4.dp),
      )
    }

    item(key = "appearance") {
      SettingsSectionCard(title = stringResource(R.string.settings_appearance)) {
        SettingsToggleRow(
          icon = Icons.Rounded.DarkMode,
          title = stringResource(R.string.settings_dark_mode),
          subtitle = stringResource(R.string.settings_dark_mode_desc),
          checked = preferences.darkMode,
          onCheckedChange = onDarkModeChange,
          testTag = "settings_dark_mode_switch",
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsToggleRow(
          icon = Icons.Rounded.Refresh,
          title = stringResource(R.string.settings_auto_refresh),
          subtitle = stringResource(R.string.settings_auto_refresh_desc),
          checked = preferences.autoRefresh,
          onCheckedChange = onAutoRefreshChange,
          testTag = "settings_auto_refresh_switch",
        )
      }
    }

    item(key = "player") {
      SettingsSectionCard(title = stringResource(R.string.settings_player_section)) {
        SettingsToggleRow(
          icon = Icons.Rounded.PlayCircleOutline,
          title = stringResource(R.string.settings_auto_play),
          subtitle = "بدء تشغيل البث مباشرة عند الضغط على القناة",
          checked = preferences.autoPlay,
          onCheckedChange = onAutoPlayChange,
          testTag = "settings_autoplay_switch",
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsToggleRow(
          icon = Icons.Rounded.WbSunny,
          title = stringResource(R.string.settings_keep_screen_on),
          subtitle = "منع إطفاء الشاشة أثناء متابعة المباريات",
          checked = preferences.keepScreenOn,
          onCheckedChange = onKeepScreenOnChange,
          testTag = "settings_keep_screen_on_switch",
        )
      }
    }

    item(key = "about") {
      SettingsSectionCard(title = stringResource(R.string.settings_data_section)) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.SportsSoccer,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
          )
          Spacer(Modifier.width(12.dp))
          Text(
            text = stringResource(R.string.settings_data_source),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
          )
          Spacer(Modifier.width(12.dp))
          Text(
            text = stringResource(R.string.settings_version_label),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          Text(
            text = "1.0.0",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
private fun SettingsSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
      Column { content() }
    }
  }
}

@Composable
private fun SettingsToggleRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(24.dp),
    )
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(Modifier.width(8.dp))
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
