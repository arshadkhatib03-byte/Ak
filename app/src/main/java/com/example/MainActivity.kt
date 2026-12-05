package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.NowPlayingOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.SonicEmerald
import com.example.ui.theme.SonicPulseTheme
import com.example.viewmodel.LibraryTab
import com.example.viewmodel.MusicViewModel

private const val ROUTE_HOME = "home"
private const val ROUTE_SEARCH = "search"
private const val ROUTE_LIBRARY = "library"
private const val ROUTE_PLAYLIST = "playlist/{playlistId}"

private data class TopNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_NAV_ITEMS = listOf(
    TopNavItem(
        route = ROUTE_HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopNavItem(
        route = ROUTE_SEARCH,
        labelRes = R.string.nav_search,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_search"
    ),
    TopNavItem(
        route = ROUTE_LIBRARY,
        labelRes = R.string.nav_library,
        selectedIcon = Icons.Filled.LibraryMusic,
        unselectedIcon = Icons.Outlined.LibraryMusic,
        testTag = "nav_library"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            SonicPulseTheme {
                SonicPulseApp()
            }
        }
    }
}

@Composable
fun SonicPulseApp(
    viewModel: MusicViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openPlaylist: (String) -> Unit = { playlistId ->
        navController.navigate("playlist/$playlistId")
    }

    val miniPlayerHeight = if (uiState.playbackState.currentSong != null) 80.dp else 0.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                NavigationRail(
                    containerColor = CharcoalSurface,
                    contentColor = InkPrimary,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.weight(0.15f))
                    TOP_NAV_ITEMS.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(item.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = { Text(stringResource(item.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ObsidianBackground,
                                selectedTextColor = SonicEmerald,
                                indicatorColor = SonicEmerald,
                                unselectedIconColor = InkMuted,
                                unselectedTextColor = InkMuted
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AppNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        uiState = uiState,
                        bottomPadding = miniPlayerHeight + 16.dp,
                        onOpenPlaylist = openPlaylist,
                        onNavigateLibraryAllSongs = {
                            viewModel.selectLibraryTab(LibraryTab.ALL_SONGS)
                            navigateTopLevel(ROUTE_LIBRARY)
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 840.dp)
                    )

                    if (uiState.playbackState.currentSong != null) {
                        val currentSongId = uiState.playbackState.currentSong!!.id
                        MiniPlayerBar(
                            playbackState = uiState.playbackState,
                            isLiked = currentSongId in uiState.tasteProfile.likedSongIds,
                            onExpandClick = { viewModel.setPlayerExpanded(true) },
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onToggleLike = { viewModel.toggleLike(currentSongId) },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .widthIn(max = 640.dp)
                                .navigationBarsPadding()
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = ObsidianBackground,
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianBackground.copy(alpha = 0.94f))
                    ) {
                        if (uiState.playbackState.currentSong != null) {
                            val currentSongId = uiState.playbackState.currentSong!!.id
                            MiniPlayerBar(
                                playbackState = uiState.playbackState,
                                isLiked = currentSongId in uiState.tasteProfile.likedSongIds,
                                onExpandClick = { viewModel.setPlayerExpanded(true) },
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onToggleLike = { viewModel.toggleLike(currentSongId) }
                            )
                        }

                        NavigationBar(
                            containerColor = CharcoalSurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            TOP_NAV_ITEMS.forEach { item ->
                                val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianBackground,
                                        selectedTextColor = SonicEmerald,
                                        indicatorColor = SonicEmerald,
                                        unselectedIconColor = InkMuted,
                                        unselectedTextColor = InkMuted
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                AppNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    uiState = uiState,
                    bottomPadding = innerPadding.calculateBottomPadding(),
                    onOpenPlaylist = openPlaylist,
                    onNavigateLibraryAllSongs = {
                        viewModel.selectLibraryTab(LibraryTab.ALL_SONGS)
                        navigateTopLevel(ROUTE_LIBRARY)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding())
                )
            }
        }

        NowPlayingOverlay(
            visible = uiState.isPlayerExpanded,
            playbackState = uiState.playbackState,
            likedSongIds = uiState.tasteProfile.likedSongIds,
            showQueue = uiState.showQueueSheet,
            onCollapse = { viewModel.setPlayerExpanded(false) },
            onTogglePlayPause = viewModel::togglePlayPause,
            onSeekTo = viewModel::seekTo,
            onSkipNext = viewModel::skipNext,
            onSkipPrevious = viewModel::skipPrevious,
            onToggleShuffle = viewModel::toggleShuffle,
            onCycleRepeat = viewModel::cycleRepeatMode,
            onToggleLike = viewModel::toggleLike,
            onToggleQueue = { viewModel.setShowQueueSheet(!uiState.showQueueSheet) },
            onSelectQueueSong = { song ->
                viewModel.playSong(song, uiState.playbackState.queue)
            }
        )

        if (uiState.showAddSongDialog) {
            com.example.ui.components.AddSongDialog(
                onDismiss = { viewModel.setShowAddSongDialog(false) },
                onConfirmAdd = { title, artist, album, genre, mood, duration, rawRes, uri ->
                    viewModel.addCustomSong(
                        title = title,
                        artist = artist,
                        album = album,
                        genre = genre,
                        mood = mood,
                        durationLabel = duration,
                        audioResId = rawRes,
                        audioUri = uri
                    )
                }
            )
        }
    }
}

@Composable
private fun AppNavHost(
    navController: androidx.navigation.NavHostController,
    viewModel: MusicViewModel,
    uiState: com.example.viewmodel.MusicUiState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onOpenPlaylist: (String) -> Unit,
    onNavigateLibraryAllSongs: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME,
        modifier = modifier
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(
                uiState = uiState,
                bottomPadding = bottomPadding,
                onPlaySong = viewModel::playSong,
                onToggleLike = viewModel::toggleLike,
                onOpenPlaylist = onOpenPlaylist,
                onPlayPlaylist = viewModel::playPlaylist,
                onGenerateVibeMix = viewModel::generateVibeMix,
                onSeeAllSongs = onNavigateLibraryAllSongs,
                onOpenAddSong = { viewModel.setShowAddSongDialog(true) },
                onRemoveCustomSong = viewModel::removeCustomSong
            )
        }

        composable(ROUTE_SEARCH) {
            SearchScreen(
                uiState = uiState,
                bottomPadding = bottomPadding,
                onQueryChange = viewModel::updateSearchQuery,
                onSelectGenre = viewModel::selectGenreFilter,
                onPlaySong = viewModel::playSong,
                onToggleLike = viewModel::toggleLike
            )
        }

        composable(ROUTE_LIBRARY) {
            LibraryScreen(
                uiState = uiState,
                bottomPadding = bottomPadding,
                onSelectTab = viewModel::selectLibraryTab,
                onPlaySong = viewModel::playSong,
                onPlaySongs = viewModel::playSongs,
                onToggleLike = viewModel::toggleLike,
                onOpenPlaylist = onOpenPlaylist,
                onOpenAddSong = { viewModel.setShowAddSongDialog(true) },
                onRemoveCustomSong = viewModel::removeCustomSong
            )
        }

        composable(
            route = ROUTE_PLAYLIST,
            arguments = listOf(navArgument("playlistId") { type = NavType.StringType })
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getString("playlistId").orEmpty()
            val playlist = uiState.findPlaylistById(playlistId)
                ?: uiState.personalizedPlaylists.firstOrNull()

            if (playlist != null) {
                PlaylistDetailScreen(
                    playlist = playlist,
                    uiState = uiState,
                    bottomPadding = bottomPadding,
                    onBackClick = { navController.popBackStack() },
                    onPlaySong = viewModel::playSong,
                    onPlayPlaylist = viewModel::playPlaylist,
                    onToggleLike = viewModel::toggleLike,
                    onToggleSavePlaylist = viewModel::toggleSavePlaylist
                )
            }
        }
    }
}
