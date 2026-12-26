package com.example.ui.player

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.model.StreamChannel
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.QuickStreamDialog
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun LivePlayerScreen(
  initialTitle: String,
  initialUrl: String,
  savedChannels: List<StreamChannel>,
  autoPlay: Boolean,
  keepScreenOn: Boolean,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val view = LocalView.current
  val activity = context as? Activity
  val lifecycleOwner = LocalLifecycleOwner.current

  var currentTitle by remember(initialTitle) { mutableStateOf(initialTitle) }
  var currentUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
  var isFullscreen by remember { mutableStateOf(false) }
  var showControls by remember { mutableStateOf(true) }
  var isPlaying by remember { mutableStateOf(autoPlay) }
  var isBuffering by remember { mutableStateOf(true) }
  var isMuted by remember { mutableStateOf(false) }
  var isLiveStream by remember { mutableStateOf(false) }
  var playbackError by remember { mutableStateOf<String?>(null) }
  var durationMs by remember { mutableLongStateOf(0L) }
  var positionMs by remember { mutableLongStateOf(0L) }
  var resizeModeIndex by remember { mutableIntStateOf(0) }
  var showQuickUrlDialog by remember { mutableStateOf(false) }

  val resizeModes =
    remember {
      listOf(
        AspectRatioFrameLayout.RESIZE_MODE_FIT to "ملاءمة",
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM to "تكبير",
        AspectRatioFrameLayout.RESIZE_MODE_FILL to "تمديد",
      )
    }

  val exoPlayer = remember {
    val dataSourceFactory =
      DefaultHttpDataSource.Factory()
        .setUserAgent("MubasherSportPlayer/1.0")
        .setAllowCrossProtocolRedirects(true)
        .setConnectTimeoutMs(15_000)
        .setReadTimeoutMs(20_000)
    ExoPlayer.Builder(context)
      .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
      .build()
      .apply {
        playWhenReady = autoPlay
        videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT
      }
  }

  // Load media item whenever currentUrl changes
  LaunchedEffect(currentUrl) {
    playbackError = null
    isBuffering = true
    if (currentUrl.isNotBlank()) {
      val builder = MediaItem.Builder().setUri(currentUrl)
      if (currentUrl.contains(".m3u8", ignoreCase = true)) {
        builder.setMimeType(MimeTypes.APPLICATION_M3U8)
      }
      exoPlayer.setMediaItem(builder.build())
      exoPlayer.prepare()
      exoPlayer.playWhenReady = autoPlay
    } else {
      isBuffering = false
      playbackError = context.getString(R.string.error_invalid_url)
    }
  }

  // Player state listener
  DisposableEffect(exoPlayer) {
    val listener =
      object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
          isBuffering = playbackState == Player.STATE_BUFFERING
          if (playbackState == Player.STATE_READY) {
            playbackError = null
            isLiveStream = exoPlayer.isCurrentMediaItemLive
            durationMs = exoPlayer.duration.coerceAtLeast(0L)
          }
        }

        override fun onIsPlayingChanged(playing: Boolean) {
          isPlaying = playing
        }

        override fun onPlayerError(error: PlaybackException) {
          isBuffering = false
          playbackError = context.getString(R.string.error_stream_playback)
        }
      }
    exoPlayer.addListener(listener)
    onDispose {
      exoPlayer.removeListener(listener)
      exoPlayer.release()
    }
  }

  // Lifecycle pause/resume
  DisposableEffect(lifecycleOwner, exoPlayer) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> exoPlayer.pause()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Keep screen on
  DisposableEffect(keepScreenOn, activity) {
    if (keepScreenOn) {
      activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    onDispose {
      activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
  }

  // Fullscreen orientation + immersive bars
  DisposableEffect(isFullscreen, activity, view) {
    val window = activity?.window
    if (window != null) {
      val controller = WindowCompat.getInsetsController(window, view)
      if (isFullscreen) {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        controller.systemBarsBehavior =
          WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
      } else {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
    }
    onDispose {
      activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
      activity?.window?.let { win ->
        WindowCompat.getInsetsController(win, view).show(WindowInsetsCompat.Type.systemBars())
      }
    }
  }

  // Auto-hide controls & poll position
  LaunchedEffect(showControls, isPlaying) {
    if (showControls && isPlaying) {
      delay(4_500L)
      showControls = false
    }
  }
  LaunchedEffect(isPlaying, exoPlayer) {
    while (true) {
      positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
      durationMs = exoPlayer.duration.coerceAtLeast(0L)
      isLiveStream = exoPlayer.isCurrentMediaItemLive
      delay(1_000L)
    }
  }

  BackHandler {
    if (isFullscreen) {
      isFullscreen = false
    } else {
      onBack()
    }
  }

  val playerContainerModifier =
    if (isFullscreen) {
      Modifier.fillMaxSize()
    } else {
      Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
    }

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(if (isFullscreen) Color.Black else MaterialTheme.colorScheme.background)
        .then(if (isFullscreen) Modifier else Modifier.statusBarsPadding().navigationBarsPadding())
  ) {
    // Video surface + broadcast overlay controls
    Box(
      modifier =
        playerContainerModifier
          .background(Color.Black)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
          ) {
            showControls = !showControls
          }
          .testTag("video_player_surface")
    ) {
      AndroidView(
        factory = { ctx ->
          PlayerView(ctx).apply {
            player = exoPlayer
            useController = false
            resizeMode = resizeModes[resizeModeIndex].first
            layoutParams =
              FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
              )
          }
        },
        update = { playerView ->
          playerView.player = exoPlayer
          playerView.resizeMode = resizeModes[resizeModeIndex].first
        },
        modifier = Modifier.fillMaxSize(),
      )

      // Loading spinner
      if (isBuffering && playbackError == null) {
        Box(
          modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      }

      // Playback Error Card
      if (playbackError != null) {
        Box(
          modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f)).padding(20.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Rounded.ErrorOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
              text = playbackError.orEmpty(),
              color = Color.White,
              style = MaterialTheme.typography.bodyMedium,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Button(
              onClick = {
                playbackError = null
                isBuffering = true
                exoPlayer.prepare()
                exoPlayer.playWhenReady = true
              },
              modifier = Modifier.testTag("player_retry_button"),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(stringResource(R.string.action_retry))
            }
          }
        }
      }

      // Overlay controls
      androidx.compose.animation.AnimatedVisibility(
        visible = showControls || playbackError != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.fillMaxSize(),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color.Black.copy(alpha = 0.72f),
                      Color.Transparent,
                      Color.Black.copy(alpha = 0.78f),
                    )
                )
              )
        ) {
          // Top control bar
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = {
                if (isFullscreen) isFullscreen = false else onBack()
              },
              modifier = Modifier.testTag("player_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = Color.White,
              )
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
              Text(
                text = currentTitle,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (isLiveStream) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  LivePulseBadge(label = stringResource(R.string.status_live))
                }
              }
            }
            IconButton(
              onClick = { resizeModeIndex = (resizeModeIndex + 1) % resizeModes.size },
              modifier = Modifier.testTag("player_aspect_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.AspectRatio,
                contentDescription = resizeModes[resizeModeIndex].second,
                tint = Color.White,
              )
            }
          }

          // Center Play/Pause
          if (playbackError == null) {
            Surface(
              onClick = {
                if (isPlaying) exoPlayer.pause() else exoPlayer.play()
              },
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
              modifier = Modifier.align(Alignment.Center).size(64.dp).testTag("player_play_pause_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                  contentDescription =
                    stringResource(if (isPlaying) R.string.action_pause else R.string.action_play),
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(34.dp),
                )
              }
            }
          }

          // Bottom control bar
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 8.dp, vertical = 6.dp)
          ) {
            if (!isLiveStream && durationMs > 0L) {
              val progress = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
              Slider(
                value = progress,
                onValueChange = { fraction ->
                  exoPlayer.seekTo((fraction * durationMs).toLong())
                },
                colors =
                  SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = Color.White.copy(alpha = 0.3f),
                  ),
                modifier = Modifier.fillMaxWidth().height(28.dp),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = {
                  isMuted = !isMuted
                  exoPlayer.volume = if (isMuted) 0f else 1f
                },
                modifier = Modifier.testTag("player_mute_button"),
              ) {
                Icon(
                  imageVector =
                    if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = stringResource(if (isMuted) R.string.action_unmute else R.string.action_mute),
                  tint = Color.White,
                )
              }

              if (isLiveStream) {
                FilledTonalButton(
                  onClick = { exoPlayer.seekToDefaultPosition() },
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                  colors =
                    ButtonDefaults.filledTonalButtonColors(
                      containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                      contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                  modifier = Modifier.testTag("player_live_edge_button"),
                ) {
                  Icon(Icons.Rounded.Sensors, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text(
                    text = stringResource(R.string.action_live_edge),
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
              } else if (durationMs > 0L) {
                Text(
                  text = "${formatMillis(positionMs)} / ${formatMillis(durationMs)}",
                  color = Color.White.copy(alpha = 0.9f),
                  style = MaterialTheme.typography.labelSmall,
                )
              }

              Spacer(Modifier.weight(1f))

              Text(
                text = resizeModes[resizeModeIndex].second,
                color = Color.White.copy(alpha = 0.78f),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(end = 4.dp),
              )

              IconButton(
                onClick = { isFullscreen = !isFullscreen },
                modifier = Modifier.testTag("player_fullscreen_button"),
              ) {
                Icon(
                  imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                  contentDescription =
                    stringResource(if (isFullscreen) R.string.action_exit_fullscreen else R.string.action_fullscreen),
                  tint = Color.White,
                )
              }
            }
          }
        }
      }
    }

    // Channel switching & quick URL panel in portrait
    if (!isFullscreen) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = currentTitle,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = currentUrl,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(Modifier.width(8.dp))
          OutlinedButton(
            onClick = { showQuickUrlDialog = true },
            modifier = Modifier.testTag("player_change_url_button"),
          ) {
            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.action_open_stream))
          }
        }
      }

      Text(
        text = "تبديل سريع بين القنوات",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
      )

      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        items(savedChannels, key = { it.id }) { channel ->
          val active = channel.streamUrl == currentUrl
          Surface(
            onClick = {
              currentTitle = channel.name
              currentUrl = channel.streamUrl
            },
            shape = RoundedCornerShape(16.dp),
            color =
              if (active) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth().testTag("player_switch_channel_${channel.id}"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                      if (active) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.surfaceContainerHighest
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (active) Icons.Rounded.Sensors else Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  tint =
                    if (active) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = channel.name,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                  color =
                    if (active) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = channel.category,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (active) {
                LivePulseBadge(label = "يعمل")
              }
            }
          }
        }
      }
    }
  }

  if (showQuickUrlDialog) {
    QuickStreamDialog(
      onDismiss = { showQuickUrlDialog = false },
      onPlay = { title, url ->
        currentTitle = title.ifBlank { "بث مباشر" }
        currentUrl = url
        showQuickUrlDialog = false
      },
    )
  }
}

private fun formatMillis(ms: Long): String {
  val totalSec = (ms / 1000).coerceAtLeast(0L)
  val minutes = totalSec / 60
  val seconds = totalSec % 60
  return "%02d:%02d".format(minutes, seconds)
}
