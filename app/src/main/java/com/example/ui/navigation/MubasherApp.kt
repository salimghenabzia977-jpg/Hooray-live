package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.local.AppPreferences
import com.example.di.AppContainer
import com.example.ui.components.QuickLiveChannelsSheet
import com.example.ui.components.QuickStreamDialog
import com.example.ui.player.LivePlayerScreen
import com.example.ui.screens.ChannelsScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MubasherSportTheme
import com.example.ui.viewmodel.ChannelsViewModel
import com.example.ui.viewmodel.MatchDetailViewModel
import com.example.ui.viewmodel.MatchesViewModel
import kotlinx.coroutines.launch

private object Routes {
  const val MATCHES = "matches"
  const val CHANNELS = "channels"
  const val FAVORITES = "favorites"
  const val SETTINGS = "settings"
  const val MATCH_DETAIL = "match_detail/{league}/{eventId}"
  const val PLAYER = "player?title={title}&url={url}"

  fun matchDetail(league: String, eventId: String) =
    "match_detail/${Uri.encode(league)}/${Uri.encode(eventId)}"

  fun player(title: String, url: String) =
    "player?title=${Uri.encode(title)}&url=${Uri.encode(url)}"
}

private data class TopDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val topDestinations =
  listOf(
    TopDestination(
      route = Routes.MATCHES,
      labelRes = R.string.nav_matches,
      selectedIcon = Icons.Rounded.SportsSoccer,
      unselectedIcon = Icons.Outlined.SportsSoccer,
      testTag = "nav_matches",
    ),
    TopDestination(
      route = Routes.CHANNELS,
      labelRes = R.string.nav_channels,
      selectedIcon = Icons.Rounded.LiveTv,
      unselectedIcon = Icons.Outlined.LiveTv,
      testTag = "nav_channels",
    ),
    TopDestination(
      route = Routes.FAVORITES,
      labelRes = R.string.nav_favorites,
      selectedIcon = Icons.Rounded.Star,
      unselectedIcon = Icons.Outlined.StarOutline,
      testTag = "nav_favorites",
    ),
    TopDestination(
      route = Routes.SETTINGS,
      labelRes = R.string.nav_settings,
      selectedIcon = Icons.Rounded.Settings,
      unselectedIcon = Icons.Outlined.Settings,
      testTag = "nav_settings",
    ),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MubasherApp(container: AppContainer) {
  val prefs by container.userPreferences.preferencesFlow.collectAsStateWithLifecycle(AppPreferences())
  val scope = rememberCoroutineScope()

  MubasherSportTheme(darkTheme = prefs.darkMode) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopChrome = topDestinations.any { it.route == currentRoute }

    val matchesViewModel: MatchesViewModel =
      viewModel(factory = MatchesViewModel.factory(container.matchesRepository, prefs = container.userPreferences))
    val channelsViewModel: ChannelsViewModel =
      viewModel(factory = ChannelsViewModel.factory(container.matchesRepository))

    val matchesState by matchesViewModel.screenState.collectAsStateWithLifecycle()
    val channels by channelsViewModel.channelsState.collectAsStateWithLifecycle()
    val selectedCategory by channelsViewModel.selectedCategoryFlow.collectAsStateWithLifecycle()
    val activeCatalogState by channelsViewModel.activeCatalogState.collectAsStateWithLifecycle()
    val quickLiveChannels by channelsViewModel.quickLiveChannels.collectAsStateWithLifecycle()
    val channelQuery by channelsViewModel.queryFlow.collectAsStateWithLifecycle()
    val isImporting by channelsViewModel.importing.collectAsStateWithLifecycle()
    val favChannels by channelsViewModel.favoriteChannels.collectAsStateWithLifecycle()
    val favMatches by channelsViewModel.favoriteMatches.collectAsStateWithLifecycle()
    val feedback by channelsViewModel.feedback.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
      feedback?.let {
        snackbarHostState.showSnackbar(it)
        channelsViewModel.clearFeedback()
      }
    }

    var pendingWatchTitle by remember { mutableStateOf<String?>(null) }
    var customUrlMatchTitle by remember { mutableStateOf<String?>(null) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 600.dp

      Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = if (showTopChrome) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
        bottomBar = {
          if (showTopChrome && !useNavRail) {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
              topDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                  selected = selected,
                  onClick = {
                    if (!selected) {
                      navController.navigate(dest.route) {
                        popUpTo(Routes.MATCHES) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                      }
                    }
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = { Text(stringResource(dest.labelRes)) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (showTopChrome && useNavRail) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              modifier = Modifier.windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
            ) {
              topDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationRailItem(
                  selected = selected,
                  onClick = {
                    if (!selected) {
                      navController.navigate(dest.route) {
                        popUpTo(Routes.MATCHES) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                      }
                    }
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = { Text(stringResource(dest.labelRes)) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }

          NavHost(
            navController = navController,
            startDestination = Routes.MATCHES,
            modifier = Modifier.weight(1f).fillMaxSize(),
          ) {
            composable(Routes.MATCHES) {
              MatchesScreen(
                state = matchesState,
                onSelectLeague = matchesViewModel::selectLeague,
                onSelectDateOffset = matchesViewModel::selectDateOffset,
                onToggleLiveOnly = matchesViewModel::toggleLiveOnly,
                onSearchQueryChange = matchesViewModel::updateSearchQuery,
                onRefresh = matchesViewModel::refresh,
                onMatchClick = { match ->
                  navController.navigate(Routes.matchDetail(match.leagueSlug, match.eventId))
                },
                onToggleFavorite = matchesViewModel::toggleFavorite,
                onWatchMatchClick = { match ->
                  pendingWatchTitle = "${match.homeTeam} ضد ${match.awayTeam}"
                },
              )
            }

            composable(Routes.CHANNELS) {
              ChannelsScreen(
                selectedCategory = selectedCategory,
                catalogState = activeCatalogState,
                savedChannels = channels,
                searchQuery = channelQuery,
                isImporting = isImporting,
                onSelectCategory = channelsViewModel::selectCategory,
                onRefreshCatalog = channelsViewModel::refreshActiveCategory,
                onSearchChange = channelsViewModel::updateSearch,
                onPlayChannel = { title, url ->
                  navController.navigate(Routes.player(title, url))
                },
                onAddChannel = channelsViewModel::addChannel,
                onImportM3u = channelsViewModel::importM3u,
                onToggleFavorite = channelsViewModel::toggleChannelFavorite,
                onDeleteChannel = channelsViewModel::deleteChannel,
              )
            }

            composable(Routes.FAVORITES) {
              FavoritesScreen(
                favoriteMatches = favMatches,
                favoriteChannels = favChannels,
                onMatchClick = { match ->
                  navController.navigate(Routes.matchDetail(match.leagueSlug, match.eventId))
                },
                onRemoveFavoriteMatch = channelsViewModel::toggleMatchFavorite,
                onPlayChannel = { title, url ->
                  navController.navigate(Routes.player(title, url))
                },
                onToggleChannelFavorite = channelsViewModel::toggleChannelFavorite,
              )
            }

            composable(Routes.SETTINGS) {
              SettingsScreen(
                preferences = prefs,
                onDarkModeChange = { scope.launch { container.userPreferences.setDarkMode(it) } },
                onAutoRefreshChange = { scope.launch { container.userPreferences.setAutoRefresh(it) } },
                onAutoPlayChange = { scope.launch { container.userPreferences.setAutoPlay(it) } },
                onKeepScreenOnChange = { scope.launch { container.userPreferences.setKeepScreenOn(it) } },
              )
            }

            composable(
              route = Routes.MATCH_DETAIL,
              arguments =
                listOf(
                  navArgument("league") { type = NavType.StringType },
                  navArgument("eventId") { type = NavType.StringType },
                ),
            ) { entry ->
              val league = entry.arguments?.getString("league").orEmpty()
              val eventId = entry.arguments?.getString("eventId").orEmpty()
              val detailViewModel: MatchDetailViewModel =
                viewModel(
                  key = "${league}_$eventId",
                  factory = MatchDetailViewModel.factory(container.matchesRepository, league, eventId),
                )
              val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()

              MatchDetailScreen(
                uiState = detailState,
                onBack = { navController.popBackStack() },
                onRetry = detailViewModel::loadDetail,
                onToggleFavorite = detailViewModel::toggleFavorite,
                onWatchLive = { title -> pendingWatchTitle = title },
              )
            }

            composable(
              route = Routes.PLAYER,
              arguments =
                listOf(
                  navArgument("title") {
                    type = NavType.StringType
                    defaultValue = "بث مباشر"
                  },
                  navArgument("url") {
                    type = NavType.StringType
                    defaultValue = ""
                  },
                ),
            ) { entry ->
              val title = entry.arguments?.getString("title").orEmpty().ifBlank { "بث مباشر" }
              val url = entry.arguments?.getString("url").orEmpty()

              LivePlayerScreen(
                initialTitle = title,
                initialUrl = url,
                savedChannels = quickLiveChannels.ifEmpty { channels },
                autoPlay = prefs.autoPlay,
                keepScreenOn = prefs.keepScreenOn,
                onBack = { navController.popBackStack() },
              )
            }
          }
        }
      }

      // One-tap live free-to-air channel sheet (no URL required!)
      pendingWatchTitle?.let { matchTitle ->
        QuickLiveChannelsSheet(
          matchTitle = matchTitle,
          channels = quickLiveChannels,
          onDismiss = { pendingWatchTitle = null },
          onSelectChannel = { title, url ->
            pendingWatchTitle = null
            navController.navigate(Routes.player(title, url))
          },
          onCustomUrlClick = {
            val saved = pendingWatchTitle
            pendingWatchTitle = null
            customUrlMatchTitle = saved
          },
        )
      }

      customUrlMatchTitle?.let { matchTitle ->
        QuickStreamDialog(
          initialTitle = matchTitle,
          onDismiss = { customUrlMatchTitle = null },
          onPlay = { title, url ->
            customUrlMatchTitle = null
            navController.navigate(Routes.player(title, url))
          },
        )
      }
    }
  }
}
