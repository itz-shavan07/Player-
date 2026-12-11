package com.shavan.lyricsvault.ui

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.PlaybackParameters
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.shavan.lyricsvault.R
import com.shavan.lyricsvault.data.local.MediaStoreTrackSource
import com.shavan.lyricsvault.data.local.Track
import com.shavan.lyricsvault.playback.PlaybackService
import com.shavan.lyricsvault.lyrics.LrcParser
import com.shavan.lyricsvault.ui.lyrics.LyricsScreen
import com.shavan.lyricsvault.ui.player.AudioControlsSheet
import com.shavan.lyricsvault.ui.components.FloatingNavigationBar
import com.shavan.lyricsvault.ui.components.TrackArtwork
import com.shavan.lyricsvault.ui.components.VaultDestination
import com.shavan.lyricsvault.ui.theme.VaultAppearance
import com.shavan.lyricsvault.ui.theme.VaultPalette
import com.shavan.lyricsvault.ui.theme.VaultThemeMode
import com.shavan.lyricsvault.ui.motion.vaultPressable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class LibrarySection(val label: String) {
    SONGS("Songs"), ALBUMS("Albums"), ARTISTS("Artists"), LIKED("Liked"), PLAYLISTS("Playlists")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyricsVaultApp(appearance: VaultAppearance, onAppearanceChange: (VaultAppearance) -> Unit) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE

    var hasPermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) }
    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var destination by remember { mutableStateOf(VaultDestination.HOME) }
    var showSettings by remember { mutableStateOf(false) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var section by remember { mutableStateOf(LibrarySection.SONGS) }
    var collection by remember { mutableStateOf<String?>(null) }
    var collectionType by remember { mutableStateOf("") }
    var player by remember { mutableStateOf<MediaController?>(null) }
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var queueVersion by remember { mutableIntStateOf(0) }
    var queueOpen by remember { mutableStateOf(false) }
    var lyricsOpen by remember { mutableStateOf(false) }
    var audioControlsOpen by remember { mutableStateOf(false) }
    var activeSleepTimerMinutes by remember { mutableStateOf<Int?>(null) }
    var selectedTrack by remember { mutableStateOf<Track?>(null) }
    var playlistName by remember { mutableStateOf("") }

    val prefs = remember { appContext.getSharedPreferences("lyrics_vault_library", Context.MODE_PRIVATE) }
    val playbackPrefs = remember { appContext.getSharedPreferences("lyrics_vault_playback", Context.MODE_PRIVATE) }
    val lyricsPrefs = remember { appContext.getSharedPreferences("lyrics_vault_lyrics", Context.MODE_PRIVATE) }
    var playbackSpeed by remember { mutableFloatStateOf(playbackPrefs.getFloat("speed", 1f).coerceIn(0.5f, 2f)) }
    var favorites by remember { mutableStateOf(prefs.getStringSet("favorites", emptySet()).orEmpty().toSet()) }
    var playlists by remember { mutableStateOf(prefs.getStringSet("playlists", emptySet()).orEmpty().toSet()) }
    var playlistTracks by remember {
        mutableStateOf(prefs.all.filterKeys { it.startsWith("playlist_") }
            .mapKeys { it.key.removePrefix("playlist_") }
            .mapValues { (_, v) -> (v as? Set<*>)?.filterIsInstance<String>()?.toSet() ?: emptySet() })
    }

    fun scan() {
        scope.launch {
            loading = true
            error = null
            try { tracks = withContext(Dispatchers.IO) { MediaStoreTrackSource(appContext.contentResolver).loadTracks() } }
            catch (e: Exception) { error = e.localizedMessage ?: "Could not scan this device." }
            finally { loading = false }
        }
    }

    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        if (granted) scan() else error = "Audio access is off. Allow it to show music stored on your phone."
    }
    LaunchedEffect(hasPermission) { if (hasPermission && tracks.isEmpty()) scan() }

    DisposableEffect(appContext) {
        val token = SessionToken(appContext, ComponentName(appContext, PlaybackService::class.java))
        val future: ListenableFuture<MediaController> = MediaController.Builder(appContext, token).buildAsync()
        future.addListener({
            runCatching { player = future.get() }.onFailure { error = "Player connection failed: " + it.localizedMessage }
        }, ContextCompat.getMainExecutor(appContext))
        onDispose { MediaController.releaseFuture(future); player = null }
    }
    DisposableEffect(player) {
        val p = player ?: return@DisposableEffect onDispose { }
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                position = p.currentPosition.coerceAtLeast(0L); duration = p.duration.coerceAtLeast(0L); queueVersion++
            }
            override fun onPlaybackStateChanged(playbackState: Int) { duration = p.duration.coerceAtLeast(0L); queueVersion++ }
            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) { queueVersion++ }
        }
        p.addListener(listener)
        onDispose { p.removeListener(listener) }
    }
    LaunchedEffect(player, playbackSpeed) {
        player?.setPlaybackParameters(PlaybackParameters(playbackSpeed))
    }
    LaunchedEffect(player, playing) {
        while (player != null && playing) {
            position = player?.currentPosition?.coerceAtLeast(0L) ?: 0L
            duration = player?.duration?.coerceAtLeast(0L) ?: 0L
            delay(400)
        }
    }

    fun toMediaItem(track: Track) = MediaItem.Builder()
        .setMediaId(track.mediaId.toString()).setUri(track.contentUri)
        .setMediaMetadata(MediaMetadata.Builder().setTitle(track.title).setArtist(track.artist)
            .setAlbumTitle(track.album).setArtworkUri(track.artworkUri?.let(android.net.Uri::parse)).build())
        .build()

    fun playTrack(track: Track) {
        val p = player ?: run { error = "Player is still connecting. Try again."; return }
        val index = tracks.indexOfFirst { it.mediaId == track.mediaId }
        if (index < 0) return
        p.setMediaItems(tracks.map(::toMediaItem), index, 0L)
        p.prepare(); p.play(); showNowPlaying = true
    }
    fun queueTrack(track: Track, playNext: Boolean) {
        val p = player ?: return
        if (playNext && p.mediaItemCount > 0) p.addMediaItem((p.currentMediaItemIndex + 1).coerceAtLeast(0), toMediaItem(track))
        else p.addMediaItem(toMediaItem(track))
        queueVersion++
    }
    fun toggleLike(track: Track) {
        val id = track.mediaId.toString()
        favorites = if (id in favorites) favorites - id else favorites + id
        prefs.edit().putStringSet("favorites", favorites).apply()
    }
    fun saveToPlaylist(name: String, track: Track) {
        val ids = (playlistTracks[name] ?: emptySet()) + track.mediaId.toString()
        playlistTracks = playlistTracks + (name to ids)
        prefs.edit().putStringSet("playlist_" + name, ids).apply()
        selectedTrack = null
    }

    val currentId = player?.currentMediaItem?.mediaId
    var currentLyrics by remember { mutableStateOf("") }
    LaunchedEffect(currentId) {
        currentLyrics = currentId?.let { lyricsPrefs.getString("track_$it", "") }.orEmpty()
    }
    LaunchedEffect(activeSleepTimerMinutes) {
        val minutes = activeSleepTimerMinutes ?: return@LaunchedEffect
        delay(minutes * 60_000L)
        player?.pause()
        activeSleepTimerMinutes = null
    }
    val currentTrack = tracks.firstOrNull { it.mediaId.toString() == currentId }
    val title = player?.mediaMetadata?.title?.toString().orEmpty().ifBlank { currentTrack?.title ?: "Nothing playing" }
    val artist = player?.mediaMetadata?.artist?.toString().orEmpty().ifBlank { currentTrack?.artist ?: "Choose a song from your library" }
    val artwork = currentTrack?.artworkUri ?: player?.mediaMetadata?.artworkUri?.toString()
    val results = remember(tracks, query) {
        if (query.isBlank()) emptyList() else tracks.filter {
            it.title.contains(query, true) || it.artist.contains(query, true) || it.album.contains(query, true)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!showSettings && !showNowPlaying) {
                    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp).padding(bottom = 7.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        AnimatedVisibility(player?.currentMediaItem != null, enter = if (appearance.motionEnabled) slideInVertically { it } + fadeIn() else androidx.compose.animation.EnterTransition.None, exit = if (appearance.motionEnabled) slideOutVertically { it } + fadeOut() else androidx.compose.animation.ExitTransition.None) {
                            MiniPlayer(title, artist, artwork, playing, position, duration, appearance.blurEnabled,
                                { showNowPlaying = true }, { if (playing) player?.pause() else player?.play() }, { player?.seekToNextMediaItem() })
                        }
                        FloatingNavigationBar(destination, {
                            destination = it
                            if (it != VaultDestination.SEARCH) query = ""
                            collection = null
                        }, motionEnabled = appearance.motionEnabled)
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (!showSettings) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 21.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("LYRICS VAULT", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, letterSpacing = 2.1.sp, fontWeight = FontWeight.Bold)
                            Text(
                                when (destination) {
                                    VaultDestination.HOME -> "Your sound, your space."
                                    VaultDestination.LIBRARY -> "Your library"
                                    VaultDestination.SEARCH -> "Find your next track"
                                },
                                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = { showSettings = true }) { Icon(painterResource(R.drawable.ic_settings), contentDescription = "Appearance", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp)) }
                    }
                }
                AnimatedContent(
                    targetState = showSettings,
                    transitionSpec = { if (appearance.motionEnabled) (fadeIn(tween(220)) + slideInVertically(tween(250)) { it / 14 }).togetherWith(fadeOut(tween(150))) else androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None },
                    label = "settings"
                ) { settings ->
                    if (settings) SettingsScreen(appearance, onAppearanceChange) { showSettings = false }
                    else AnimatedContent(
                        targetState = destination,
                        transitionSpec = {
                            if (appearance.motionEnabled) (fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 18 })
                                .togetherWith(fadeOut(tween(140)))
                            else androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
                        },
                        label = "destination-switch"
                    ) { activeDestination ->
                        when (activeDestination) {
                        VaultDestination.HOME -> HomeScreen(
                            tracks.size, hasPermission, loading, error, tracks, favorites, currentId, query,
                            { query = it },
                            { if (hasPermission) scan() else permissionRequest.launch(permission) },
                            { destination = VaultDestination.LIBRARY },
                            ::playTrack, ::toggleLike, { selectedTrack = it }
                        )
                        VaultDestination.LIBRARY -> LibraryScreen(
                            tracks, favorites, playlists, playlistTracks, section, collection, collectionType, appearance.compactRows, loading, error,
                            { section = it; collection = null },
                            { name, type -> collection = name; collectionType = type },
                            { collection = null },
                            { if (hasPermission) scan() else permissionRequest.launch(permission) },
                            ::playTrack, ::toggleLike, { selectedTrack = it }
                        )
                        VaultDestination.SEARCH -> SearchScreen(
                            query, { query = it }, results, favorites, appearance.compactRows, ::playTrack, ::toggleLike,
                            { selectedTrack = it }, hasPermission, { permissionRequest.launch(permission) }
                        )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showNowPlaying && player?.currentMediaItem != null,
            modifier = Modifier.fillMaxSize(),
            enter = if (appearance.motionEnabled) fadeIn(tween(220)) + scaleIn(initialScale = 0.94f) + slideInVertically(tween(260)) { it / 7 } else androidx.compose.animation.EnterTransition.None,
            exit = if (appearance.motionEnabled) fadeOut(tween(160)) + scaleOut(targetScale = 0.98f) else androidx.compose.animation.ExitTransition.None
        ) {
            NowPlayingScreen(
                title, artist, artwork, playing, position, duration,
                player?.shuffleModeEnabled == true, player?.repeatMode ?: Player.REPEAT_MODE_OFF,
                currentTrack?.let { it.mediaId.toString() in favorites } == true,
                appearance.blurEnabled, appearance.motionEnabled,
                { showNowPlaying = false },
                { if (playing) player?.pause() else player?.play() },
                { player?.seekToNextMediaItem() }, { player?.seekToPreviousMediaItem() },
                { player?.seekTo(it.toLong()) },
                { player?.let { p -> p.shuffleModeEnabled = !p.shuffleModeEnabled } },
                { player?.let { p -> p.repeatMode = when (p.repeatMode) {
                    Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                    Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                    else -> Player.REPEAT_MODE_OFF
                } } },
                { currentTrack?.let(::toggleLike) }, { queueOpen = true },
                { next -> if (next) player?.seekToNextMediaItem() else player?.seekToPreviousMediaItem() },
                playbackSpeed,
                { speed -> playbackSpeed = speed; playbackPrefs.edit().putFloat("speed", speed).apply() },
                { lyricsOpen = true },
                { audioControlsOpen = true }
            )
        }
    }

    if (queueOpen) ModalBottomSheet(
        onDismissRequest = { queueOpen = false },
        containerColor = MaterialTheme.colorScheme.surface
    ) { QueueSheet(player, queueVersion) { queueOpen = false } }

    if (lyricsOpen && currentTrack != null) ModalBottomSheet(
        onDismissRequest = { lyricsOpen = false },
        containerColor = MaterialTheme.colorScheme.surface,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        LyricsScreen(
            trackTitle = title,
            rawLyrics = currentLyrics,
            positionMs = position,
            onSeekToMs = { player?.seekTo(it) },
            onSaveLyrics = { updated ->
                currentLyrics = updated
                currentId?.let { lyricsPrefs.edit().putString("track_$it", updated).apply() }
            },
            onClose = { lyricsOpen = false }
        )
    }

    if (audioControlsOpen) ModalBottomSheet(
        onDismissRequest = { audioControlsOpen = false },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        AudioControlsSheet(
            currentSpeed = playbackSpeed,
            onSpeedChange = { speed ->
                playbackSpeed = speed
                playbackPrefs.edit().putFloat("speed", speed).apply()
            },
            activeSleepTimerMinutes = activeSleepTimerMinutes,
            onSleepTimerSelect = { activeSleepTimerMinutes = it }
        )
    }

    if (selectedTrack != null) AlertDialog(
        onDismissRequest = { selectedTrack = null },
        title = { Text("Add to your music") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                TextButton(onClick = { queueTrack(selectedTrack!!, true); selectedTrack = null }) { Text("Play next") }
                TextButton(onClick = { queueTrack(selectedTrack!!, false); selectedTrack = null }) { Text("Add to queue") }
                HorizontalDivider()
                playlists.sorted().forEach { name -> TextButton(onClick = { saveToPlaylist(name, selectedTrack!!) }) { Text("Add to " + name) } }
                OutlinedTextField(
                    value = playlistName, onValueChange = { playlistName = it }, label = { Text("New playlist") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val name = playlistName.trim()
                if (name.isNotEmpty()) {
                    playlists = playlists + name
                    prefs.edit().putStringSet("playlists", playlists).apply()
                    saveToPlaylist(name, selectedTrack!!)
                    playlistName = ""
                }
            }) { Text("Create & add") }
        },
        dismissButton = { TextButton(onClick = { selectedTrack = null }) { Text("Done") } }
    )
}

@Composable
private fun HomeScreen(
    count: Int, allowed: Boolean, loading: Boolean, error: String?, tracks: List<Track>, liked: Set<String>, currentId: String?,
    searchQuery: String, onSearch: (String) -> Unit,
    onScan: () -> Unit, onLibrary: () -> Unit, onPlay: (Track) -> Unit, onLike: (Track) -> Unit, onMore: (Track) -> Unit
) {
    val homeTracks = remember(tracks, searchQuery) {
        if (searchQuery.isBlank()) tracks.take(5) else tracks.filter {
            it.title.contains(searchQuery, true) || it.artist.contains(searchQuery, true) || it.album.contains(searchQuery, true)
        }
    }
    val emptyAction: () -> Unit = if (searchQuery.isBlank()) onScan else { { onSearch("") } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearch,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search songs, artists, albums…") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp)
            )
        }
        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = .22f), MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.secondary.copy(alpha = .10f)))).padding(22.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("MADE FOR YOUR MUSIC", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Bold)
                        Text("Press play. Leave the noise behind.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(if (allowed) count.toString() + " tracks in your phone library" else "Your music stays on this device. No account. No upload.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Button(onClick = if (allowed) onLibrary else onScan) { Text(if (allowed) "Open library" else "Allow music access") }
                            if (allowed) OutlinedButton(onClick = onScan, enabled = !loading) { Text(if (loading) "Scanning…" else "Rescan") }
                        }
                    }
                }
            }
        }
        if (error != null) item { Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (searchQuery.isBlank()) "Your music" else "Search results", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onLibrary) { Text("See library") }
            }
        }
        if (!allowed) item { EmptyCard("Your library is waiting", "Allow audio access to find songs stored on this phone.", "Allow access", onScan) }
        else if (homeTracks.isEmpty() && !loading) item {
            EmptyCard(if (searchQuery.isBlank()) "No songs found yet" else "No matches",
                if (searchQuery.isBlank()) "Add audio to your device, then scan again." else "Try another song, artist or album name.",
                if (searchQuery.isBlank()) "Scan again" else "Clear search", emptyAction)
        }
        else items(homeTracks, key = { it.mediaId }) { t ->
            TrackRow(t, t.mediaId.toString() in liked, t.mediaId.toString() == currentId, false,
                { onPlay(t) }, { onLike(t) }, { onMore(t) })
        }
    }
}

@Composable
private fun LibraryScreen(
    tracks: List<Track>, liked: Set<String>, playlists: Set<String>, playlistTracks: Map<String, Set<String>>,
    section: LibrarySection, collection: String?, collectionType: String, compact: Boolean, loading: Boolean, error: String?,
    onSection: (LibrarySection) -> Unit, onCollection: (String, String) -> Unit, onBack: () -> Unit, onScan: () -> Unit,
    onPlay: (Track) -> Unit, onLike: (Track) -> Unit, onMore: (Track) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        if (collection == null) LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(LibrarySection.entries) { s -> FilterChip(section == s, { onSection(s) }, label = { Text(s.label) }) }
        } else TextButton(onClick = onBack, modifier = Modifier.padding(horizontal = 10.dp)) { Text("‹  " + section.label) }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 18.dp)) }

        val songList = when {
            section == LibrarySection.LIKED && collection == null -> tracks.filter { it.mediaId.toString() in liked }
            collectionType == "album" -> tracks.filter { it.album == collection }
            collectionType == "artist" -> tracks.filter { it.artist == collection }
            collectionType == "playlist" -> tracks.filter { it.mediaId.toString() in (playlistTracks[collection] ?: emptySet()) }
            else -> tracks
        }
        when {
            section == LibrarySection.ALBUMS && collection == null -> {
                val groups = tracks.groupBy { it.album.ifBlank { "Unknown album" } }.toList().sortedBy { it.first.lowercase() }
                LazyColumn(contentPadding = PaddingValues(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(groups, key = { it.first }) { (name, songs) -> CollectionRow(name, songs.size.toString() + " tracks", songs.firstOrNull()?.artworkUri) { onCollection(name, "album") } }
                }
            }
            section == LibrarySection.ARTISTS && collection == null -> {
                val groups = tracks.groupBy { it.artist.ifBlank { "Unknown artist" } }.toList().sortedBy { it.first.lowercase() }
                LazyColumn(contentPadding = PaddingValues(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(groups, key = { it.first }) { (name, songs) -> CollectionRow(name, songs.size.toString() + " tracks", songs.firstOrNull()?.artworkUri) { onCollection(name, "artist") } }
                }
            }
            section == LibrarySection.PLAYLISTS && collection == null -> {
                LazyColumn(contentPadding = PaddingValues(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(playlists.sorted(), key = { it }) { name -> CollectionRow(name, (playlistTracks[name]?.size ?: 0).toString() + " saved tracks", null) { onCollection(name, "playlist") } }
                    if (playlists.isEmpty()) item { EmptyCard("No playlists yet", "Use the menu beside a song to create one.", "Browse songs") { onSection(LibrarySection.SONGS) } }
                }
            }
            else -> {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (collection == null && section == LibrarySection.SONGS) item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tracks.size.toString() + " songs", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                            TextButton(onClick = onScan) { Text("Rescan") }
                        }
                    }
                    items(songList, key = { it.mediaId }) { t -> TrackRow(t, t.mediaId.toString() in liked, false, compact, { onPlay(t) }, { onLike(t) }, { onMore(t) }) }
                    if (songList.isEmpty() && !loading) item {
                        EmptyCard(if (section == LibrarySection.LIKED) "Nothing liked yet" else "No tracks here",
                            if (section == LibrarySection.LIKED) "Save a song from its menu to find it here." else "Scan your music library to refresh this view.",
                            "Rescan", onScan)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchScreen(
    query: String, onQuery: (String) -> Unit, results: List<Track>, liked: Set<String>, compact: Boolean,
    onPlay: (Track) -> Unit, onLike: (Track) -> Unit, onMore: (Track) -> Unit, allowed: Boolean, onAccess: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(query, onQuery, Modifier.fillMaxWidth().padding(horizontal = 17.dp),
            placeholder = { Text("Songs, artists, albums…") }, singleLine = true, shape = RoundedCornerShape(18.dp))
        when {
            !allowed -> EmptyCard("Music access is off", "Allow access before searching your phone's songs.", "Allow access", onAccess)
            query.isBlank() -> Text("Search your offline library", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(22.dp))
            results.isEmpty() -> EmptyCard("No matches", "Try another song, artist or album name.", "Clear search") { onQuery("") }
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                item { Text(results.size.toString() + " results", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                items(results, key = { it.mediaId }) { t -> TrackRow(t, t.mediaId.toString() in liked, false, compact, { onPlay(t) }, { onLike(t) }, { onMore(t) }) }
            }
        }
    }
}

@Composable
private fun TrackRow(track: Track, liked: Boolean, current: Boolean, compact: Boolean, onPlay: () -> Unit, onLike: () -> Unit, onMore: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (compact) 58.dp else 70.dp).clip(RoundedCornerShape(16.dp))
            .background(if (current) MaterialTheme.colorScheme.primary.copy(alpha = .10f) else Color.Transparent)
            .clickable(onClick = onPlay).padding(horizontal = 7.dp, vertical = if (compact) 5.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrackArtwork(track.artworkUri, Modifier.size(if (compact) 46.dp else 52.dp), 12.dp)
        Column(Modifier.weight(1f).padding(start = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(track.title, color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist + " · " + track.album, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box {
            TextButton(onClick = { expanded = true }, contentPadding = PaddingValues(horizontal = 7.dp)) { Icon(painterResource(R.drawable.ic_more_vert), contentDescription = "Song options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp)) }
            DropdownMenu(expanded, { expanded = false }) {
                DropdownMenuItem(text = { Text(if (liked) "Remove from liked" else "Add to liked") }, onClick = { expanded = false; onLike() })
                DropdownMenuItem(text = { Text("Queue / playlist options") }, onClick = { expanded = false; onMore() })
            }
        }
    }
}

@Composable
private fun CollectionRow(title: String, subtitle: String, artwork: String?, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(7.dp), verticalAlignment = Alignment.CenterVertically) {
        TrackArtwork(artwork, Modifier.size(52.dp), 13.dp)
        Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 25.sp)
    }
}

@Composable
private fun EmptyCard(title: String, subtitle: String, action: String, onAction: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        OutlinedButton(onClick = onAction) { Text(action) }
    }
}

@Composable
private fun MiniPlayer(
    title: String, artist: String, artwork: String?, playing: Boolean, position: Long, duration: Long, blur: Boolean,
    onExpand: () -> Unit, onToggle: () -> Unit, onNext: () -> Unit
) {
    val fraction = if (duration > 0) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
    val progress by animateFloatAsState(fraction, tween(320), label = "mini-progress")
    Surface(Modifier.fillMaxWidth().shadow(18.dp, RoundedCornerShape(22.dp)).clickable(onClick = onExpand),
        shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface.copy(alpha = if (blur) .92f else 1f), tonalElevation = 6.dp) {
        Column {
            Box(Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(MaterialTheme.colorScheme.primary))
            }
            Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                TrackArtwork(artwork, Modifier.size(43.dp), 11.dp)
                Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(artist, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1)
                }
                TextButton(onClick = onToggle) { Icon(painterResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play_arrow), contentDescription = if (playing) "Pause" else "Play", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(23.dp)) }
                TextButton(onClick = onNext) { Icon(painterResource(R.drawable.ic_skip_next), contentDescription = "Next track", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(23.dp)) }
            }
        }
    }
}

@Composable
private fun NowPlayingScreen(
    title: String, artist: String, artwork: String?, playing: Boolean, position: Long, duration: Long,
    shuffle: Boolean, repeat: Int, liked: Boolean, blur: Boolean, motion: Boolean,
    onBack: () -> Unit, onToggle: () -> Unit, onNext: () -> Unit, onPrevious: () -> Unit, onSeek: (Float) -> Unit,
    onShuffle: () -> Unit, onRepeat: () -> Unit, onLike: () -> Unit, onQueue: () -> Unit, onSwipe: (Boolean) -> Unit,
    playbackSpeed: Float, onSpeedChange: (Float) -> Unit,
    onLyrics: () -> Unit, onAudioControls: () -> Unit
) {
    val fraction = if (duration > 0) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
    val progress by animateFloatAsState(fraction, tween(250), label = "player-progress")
    val motionTransition = rememberInfiniteTransition(label = "player-artwork-motion")
    val glowAlpha by motionTransition.animateFloat(
        initialValue = 0.10f, targetValue = 0.30f,
        animationSpec = infiniteRepeatable(tween(1500), repeatMode = RepeatMode.Reverse),
        label = "artwork-glow"
    )
    val haloRotation by motionTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "artwork-halo-rotation"
    )
    var speedMenuExpanded by remember { mutableStateOf(false) }
    val shuffleRotation by animateFloatAsState(if (shuffle) 180f else 0f, tween(240), label = "shuffle-rotation")
    val repeatRotation by animateFloatAsState(if (repeat == Player.REPEAT_MODE_OFF) 0f else 180f, tween(240), label = "repeat-rotation")
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (artwork != null) {
            TrackArtwork(artwork, Modifier.fillMaxSize().then(if (blur) Modifier.blur(58.dp) else Modifier), 0.dp)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .30f), Color.Black.copy(alpha = .76f), MaterialTheme.colorScheme.background))))
        }
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_expand_down), contentDescription = "Close player", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(26.dp)) }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NOW PLAYING", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Text("From your library", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
                TextButton(onClick = onQueue) { Icon(painterResource(R.drawable.ic_queue_music), contentDescription = "Playback queue", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp)) }
            }
            BoxWithConstraints(
                Modifier.weight(1f).fillMaxWidth().padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                val artworkSize = minOf(maxWidth - 20.dp, maxHeight).coerceAtMost(420.dp)
                Box(Modifier.size(artworkSize), contentAlignment = Alignment.Center) {
                    if (motion && playing) {
                        Box(
                            Modifier.fillMaxSize().padding(3.dp)
                                .graphicsLayer { rotationZ = haloRotation }
                                .border(
                                    1.dp,
                                    Brush.sweepGradient(listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                        MaterialTheme.colorScheme.secondary.copy(alpha = glowAlpha),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    )),
                                    CircleShape
                                )
                        )
                    }
                    TrackArtwork(
                        artwork,
                        Modifier.fillMaxSize().padding(12.dp)
                            .shadow(
                                26.dp, RoundedCornerShape(28.dp),
                                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = if (motion && playing) glowAlpha else 0.08f),
                                spotColor = MaterialTheme.colorScheme.secondary.copy(alpha = if (motion && playing) glowAlpha else 0.04f)
                            )
                            .pointerInput(motion) {
                                if (motion) {
                                    var delta = 0f
                                    detectHorizontalDragGestures(
                                        onHorizontalDrag = { _, amount -> delta += amount },
                                        onDragEnd = { if (abs(delta) > 55f) onSwipe(delta < 0f); delta = 0f },
                                        onDragCancel = { delta = 0f }
                                    )
                                }
                            },
                        28.dp
                    )
                }
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(artist, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, maxLines = 1)
                    }
                    TextButton(onClick = onLike) { Icon(painterResource(if (liked) R.drawable.ic_favorite else R.drawable.ic_favorite_border), contentDescription = if (liked) "Remove from liked" else "Add to liked", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp)) }
                }
                Slider(value = progress * duration.coerceAtLeast(1L).toFloat(), onValueChange = onSeek,
                    valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                    colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatTime(position), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    Text(formatTime(duration), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        TextButton(onClick = { speedMenuExpanded = true }) {
                            Text("${playbackSpeed}×", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(expanded = speedMenuExpanded, onDismissRequest = { speedMenuExpanded = false }) {
                            listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f).forEach { speed ->
                                DropdownMenuItem(
                                    text = { Text("${speed}×") },
                                    onClick = { speedMenuExpanded = false; onSpeedChange(speed) },
                                    trailingIcon = { if (playbackSpeed == speed) Text("✓", color = MaterialTheme.colorScheme.primary) }
                                )
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onLyrics, modifier = Modifier.weight(1f)) { Text("Lyrics") }
                    OutlinedButton(onClick = onAudioControls, modifier = Modifier.weight(1f)) { Text("Audio & timer") }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onShuffle) { Icon(painterResource(R.drawable.ic_shuffle), contentDescription = if (shuffle) "Shuffle on" else "Shuffle off", tint = if (shuffle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = shuffleRotation }) }
                    TextButton(onClick = onPrevious) { Icon(painterResource(R.drawable.ic_skip_previous), contentDescription = "Previous track", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(28.dp)) }
                    Surface(
                        Modifier.size(68.dp).then(
                            if (motion) Modifier.vaultPressable(scaleDown = 0.90f, onClick = onToggle)
                            else Modifier.clickable(onClick = onToggle)
                        ),
                        shape = CircleShape, color = MaterialTheme.colorScheme.primary
                    ) {
                        Box(contentAlignment = Alignment.Center) { Icon(painterResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play_arrow), contentDescription = if (playing) "Pause" else "Play", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(30.dp)) }
                    }
                    TextButton(onClick = onNext) { Icon(painterResource(R.drawable.ic_skip_next), contentDescription = "Next track", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(28.dp)) }
                    TextButton(onClick = onRepeat) {
                        Icon(
                            painterResource(R.drawable.ic_repeat),
                            contentDescription = if (repeat == Player.REPEAT_MODE_OFF) "Repeat off" else if (repeat == Player.REPEAT_MODE_ONE) "Repeat one" else "Repeat all",
                            tint = if (repeat != Player.REPEAT_MODE_OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = repeatRotation }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueSheet(player: MediaController?, revision: Int, onClose: () -> Unit) {
    val count = player?.mediaItemCount ?: 0
    val rowHeightPx = with(LocalDensity.current) { 64.dp.toPx() }
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 28.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Up next", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(count.toString() + " tracks in queue", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = { player?.clearMediaItems(); onClose() }) { Text("Clear") }
        }
        LazyColumn(Modifier.heightIn(max = 470.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items((0 until count).toList(), key = { index -> (player?.getMediaItemAt(index)?.mediaId ?: index.toString()) + "-" + revision }) { index ->
                val item = player?.getMediaItemAt(index)
                val current = player?.currentMediaItemIndex == index
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(if (current) MaterialTheme.colorScheme.primary.copy(alpha = .10f) else Color.Transparent)
                    .padding(horizontal = 7.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).clickable { player?.seekTo(index, 0L); player?.play() }.padding(vertical = 5.dp)) {
                        Text(item?.mediaMetadata?.title?.toString().orEmpty().ifBlank { "Unknown track" },
                            color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item?.mediaMetadata?.artist?.toString().orEmpty(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                    Text(
                        "⠿",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            .pointerInput(index, count, revision) {
                                var draggedDistance = 0f
                                detectDragGestures(
                                    onDragStart = { draggedDistance = 0f },
                                    onDrag = { change, dragAmount -> change.consume(); draggedDistance += dragAmount.y },
                                    onDragEnd = {
                                        val offset = (draggedDistance / rowHeightPx).roundToInt()
                                        val target = (index + offset).coerceIn(0, (count - 1).coerceAtLeast(0))
                                        if (target != index) player?.moveMediaItem(index, target)
                                    },
                                    onDragCancel = { draggedDistance = 0f }
                                )
                            }
                    )
                    TextButton(onClick = { player?.removeMediaItem(index) }) { Text("×", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(appearance: VaultAppearance, onChange: (VaultAppearance) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹  Back") }
            Text("Appearance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingHeading("Theme mode", "Choose how the app looks throughout the day.")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VaultThemeMode.entries) { mode ->
                        FilterChip(appearance.mode == mode, { onChange(appearance.copy(mode = mode)) },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) })
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingHeading("Accent palette", "Give the player its own colour.")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(VaultPalette.entries) { palette ->
                        Column(Modifier.width(88.dp).clip(RoundedCornerShape(15.dp)).background(MaterialTheme.colorScheme.surface)
                            .clickable { onChange(appearance.copy(palette = palette)) }.padding(9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Box(Modifier.size(36.dp).clip(CircleShape).background(Brush.linearGradient(listOf(palette.darkAccent, palette.partner)))) {
                                if (appearance.palette == palette) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("✓", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(palette.title, fontSize = 10.sp, maxLines = 2, minLines = 2)
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                SettingHeading("Text size", "Adjust the size of text throughout the app.")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Small", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    Text("Default", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    Text("Large", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                }
                Slider(
                    value = appearance.fontScale,
                    onValueChange = { onChange(appearance.copy(fontScale = it)) },
                    valueRange = 0.85f..1.25f,
                    steps = 7
                )
                Text("${(appearance.fontScale * 100).roundToInt()}% text size", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            SettingToggle("AMOLED black", "True black backgrounds on dark theme.", appearance.amoled) { onChange(appearance.copy(amoled = it)) }
            SettingToggle("Artwork blur", "Soft blurred artwork behind the full player.", appearance.blurEnabled) { onChange(appearance.copy(blurEnabled = it)) }
            SettingToggle("Motion effects", "Smooth transitions and responsive motion.", appearance.motionEnabled) { onChange(appearance.copy(motionEnabled = it)) }
            SettingToggle("Compact song rows", "Fit more tracks with less clutter.", appearance.compactRows) { onChange(appearance.copy(compactRows = it)) }
            Text("Playback speed is available from the Now Playing screen and is remembered on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { onChange(VaultAppearance()) }, modifier = Modifier.fillMaxWidth()) { Text("Reset appearance") }
            Text("Your appearance choices are saved on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SettingHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SettingToggle(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked, onCheckedChange = onChecked)
    }
}

private fun formatTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%d:%02d", total / 60, total % 60)
}
