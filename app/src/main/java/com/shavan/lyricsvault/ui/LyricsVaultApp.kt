package com.shavan.lyricsvault.ui

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.shavan.lyricsvault.data.local.MediaStoreTrackSource
import com.shavan.lyricsvault.data.local.Track
import com.shavan.lyricsvault.playback.PlaybackService
import com.shavan.lyricsvault.ui.components.FloatingNavigationBar
import com.shavan.lyricsvault.ui.components.VaultDestination
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import com.google.common.util.concurrent.ListenableFuture

private val Gold = Color(0xFFD8B66F)
private val Muted = Color(0xFF9AA4B2)
private val Panel = Color(0xFF171D26)

@Composable
fun LyricsVaultApp() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED)
    }
    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var destination by remember { mutableStateOf(VaultDestination.HOME) }
    var query by remember { mutableStateOf("") }
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var playingIndex by remember { mutableIntStateOf(-1) }
    var isPlaying by remember { mutableStateOf(false) }
    var duration by remember { mutableLongStateOf(0L) }
    var position by remember { mutableLongStateOf(0L) }
    var showQueue by remember { mutableStateOf(false) }
    var showPlaylists by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    val prefs = remember { appContext.getSharedPreferences("lyrics_vault", Context.MODE_PRIVATE) }
    var favorites by remember { mutableStateOf(prefs.getStringSet("favorites", emptySet()).orEmpty().toSet()) }
    var playlists by remember {
        mutableStateOf(prefs.getStringSet("playlists", emptySet()).orEmpty().toSet())
    }
    var playlistTracks by remember {
        mutableStateOf(prefs.all.filterKeys { it.startsWith("playlist_") }.mapKeys { it.key.removePrefix("playlist_") }
            .mapValues { (_, value) -> (value as? Set<*>)?.filterIsInstance<String>()?.toSet() ?: emptySet() })
    }
    var trackToAdd by remember { mutableStateOf<Track?>(null) }

    fun scanLibrary() {
        scope.launch {
            loading = true
            error = null
            try {
                tracks = MediaStoreTrackSource(appContext.contentResolver).loadTracks()
            } catch (e: Exception) {
                error = e.localizedMessage ?: "Music library scan failed."
            } finally {
                loading = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        if (granted) {
            scanLibrary()
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            error = "Audio permission is needed to show music stored on this device."
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission && tracks.isEmpty()) scanLibrary()
    }

    DisposableEffect(appContext) {
        val token = SessionToken(appContext, ComponentName(appContext, PlaybackService::class.java))
        val future: ListenableFuture<MediaController> = MediaController.Builder(appContext, token).buildAsync()
        future.addListener({
            try { controller = future.get() } catch (e: Exception) { error = "Player service could not start: ${e.localizedMessage}" }
        }, ContextCompat.getMainExecutor(appContext))
        onDispose {
            MediaController.releaseFuture(future)
            controller = null
        }
    }

    DisposableEffect(controller) {
        val player = controller
        if (player == null) return@DisposableEffect onDispose { }
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                playingIndex = player.currentMediaItemIndex
                duration = player.duration.coerceAtLeast(0L)
                position = player.currentPosition.coerceAtLeast(0L)
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                duration = player.duration.coerceAtLeast(0L)
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(controller, isPlaying) {
        while (controller != null && isPlaying) {
            position = controller?.currentPosition?.coerceAtLeast(0L) ?: 0L
            duration = controller?.duration?.coerceAtLeast(0L) ?: 0L
            delay(500)
        }
    }

    fun playTrack(index: Int) {
        val player = controller ?: run { error = "Player is still starting. Try again in a moment."; return }
        val mediaItems = tracks.map { track ->
            MediaItem.Builder().setMediaId(track.mediaId.toString()).setUri(track.contentUri)
                .setMediaMetadata(MediaMetadata.Builder().setTitle(track.title).setArtist(track.artist)
                    .setAlbumTitle(track.album).setArtworkUri(track.artworkUri?.let(android.net.Uri::parse)).build()).build()
        }
        player.setMediaItems(mediaItems, index, 0L)
        player.prepare()
        player.play()
        playingIndex = index
    }

    fun toggleFavorite(track: Track) {
        val key = track.mediaId.toString()
        favorites = if (key in favorites) favorites - key else favorites + key
        prefs.edit().putStringSet("favorites", favorites).apply()
    }

    fun addTrackToPlaylist(name: String, track: Track) {
        val updated = (playlistTracks[name] ?: emptySet()) + track.mediaId.toString()
        playlistTracks = playlistTracks + (name to updated)
        prefs.edit().putStringSet("playlist_$name", updated).apply()
        trackToAdd = null
    }

    val visibleTracks = remember(tracks, destination, query, favorites, playlistTracks) {
        val base = when (destination) {
            VaultDestination.LIKED -> tracks.filter { it.mediaId.toString() in favorites }
            else -> tracks
        }
        if (destination == VaultDestination.SEARCH || query.isNotBlank()) {
            base.filter { it.title.contains(query, true) || it.artist.contains(query, true) || it.album.contains(query, true) }
        } else base
    }

    Scaffold(
        containerColor = Color(0xFF0B0E13),
        bottomBar = {
            FloatingNavigationBar(
                selectedDestination = destination,
                onSelect = { destination = it; if (it != VaultDestination.SEARCH) query = "" },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("LYRICS VAULT", color = Gold, fontSize = 11.sp, letterSpacing = 2.2.sp, fontWeight = FontWeight.Bold)
                    Text(
                        when (destination) {
                            VaultDestination.HOME -> "Your sound. Your space."
                            VaultDestination.LIBRARY -> "Your library"
                            VaultDestination.SEARCH -> "Find a track"
                            VaultDestination.ALBUMS -> "Albums & artists"
                            VaultDestination.LIKED -> "Liked songs"
                        },
                        color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = { if (hasPermission) scanLibrary() else permissionLauncher.launch(permission) }) {
                    Text("SCAN", color = Gold, fontWeight = FontWeight.Bold)
                }
            }

            if (destination == VaultDestination.SEARCH) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Song, artist or album") }, singleLine = true,
                    shape = RoundedCornerShape(18.dp), colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = Color(0xFF343D49),
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        cursorColor = Gold
                    )
                )
            }

            if (destination == VaultDestination.HOME) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Panel)
                ) {
                    Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF302A1D), Color(0xFF171D26)))).padding(20.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("YOUR OFFLINE COLLECTION", color = Gold, fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
                            Text("Music that moves\nwith you.", color = Color.White, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                            Text(if (hasPermission) "${tracks.size} tracks found on this device" else "Give audio access to discover music on your phone.", color = Muted, fontSize = 13.sp)
                            Button(
                                onClick = { if (hasPermission) destination = VaultDestination.LIBRARY else permissionLauncher.launch(permission) },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF17130A)),
                                shape = RoundedCornerShape(14.dp)
                            ) { Text(if (hasPermission) "Open my library" else "Allow music access") }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("TRACKS", tracks.size.toString(), Modifier.weight(1f))
                    StatCard("LIKED", favorites.size.toString(), Modifier.weight(1f))
                    StatCard("PLAYLISTS", playlists.size.toString(), Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Recently available", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { destination = VaultDestination.LIBRARY }) { Text("See all", color = Gold) }
                }
            }

            if (destination == VaultDestination.ALBUMS) {
                Text("Artists  ·  ${tracks.map { it.artist }.distinct().size}", color = Muted, fontSize = 13.sp)
                Text("Albums  ·  ${tracks.map { it.album }.distinct().size}", color = Muted, fontSize = 13.sp)
                Text("Your music is grouped by its embedded artist and album tags.", color = Muted, fontSize = 12.sp)
            }

            if (loading) {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = Gold)
                Text("Scanning audio on this device…", color = Muted, fontSize = 13.sp)
            }
            error?.let { Text(it, color = Color(0xFFFF8D8D), fontSize = 12.sp) }

            if (!hasPermission && destination != VaultDestination.HOME) {
                EmptyState("Music access is off", "Allow access so Lyrics Vault can read audio files stored on this device.") {
                    permissionLauncher.launch(permission)
                }
            } else if (hasPermission && visibleTracks.isEmpty() && !loading) {
                EmptyState(
                    if (destination == VaultDestination.LIKED) "No liked songs yet" else "No music found",
                    if (destination == VaultDestination.LIKED) "Tap the heart beside a track to save it here." else "Try scanning again, or check that your audio files are stored on this device."
                ) { scanLibrary() }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = true),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val list = if (destination == VaultDestination.HOME) tracks.take(8) else visibleTracks
                    itemsIndexed(list, key = { _, track -> track.mediaId }) { index, track ->
                        TrackRow(
                            track = track,
                            playing = playingIndex >= 0 && controller?.currentMediaItem?.mediaId == track.mediaId.toString() && isPlaying,
                            liked = track.mediaId.toString() in favorites,
                            onPlay = { playTrack(tracks.indexOfFirst { it.mediaId == track.mediaId }) },
                            onLike = { toggleFavorite(track) },
                            onAdd = { trackToAdd = track }
                        )
                    }
                }
            }

            AnimatedVisibility(playingIndex >= 0 && controller?.currentMediaItem != null) {
                MiniPlayer(
                    title = controller?.mediaMetadata?.title?.toString().orEmpty().ifBlank { "Unknown track" },
                    artist = controller?.mediaMetadata?.artist?.toString().orEmpty().ifBlank { "Unknown artist" },
                    playing = isPlaying, position = position, duration = duration,
                    onPlayPause = { if (isPlaying) controller?.pause() else controller?.play() },
                    onNext = { controller?.seekToNextMediaItem() },
                    onPrevious = { controller?.seekToPreviousMediaItem() },
                    onSeek = { controller?.seekTo(it.toLong()) },
                    onQueue = { showQueue = true }
                )
            }
        }
    }

    if (showQueue) {
        AlertDialog(
            onDismissRequest = { showQueue = false },
            title = { Text("Playback queue") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    tracks.forEachIndexed { index, track ->
                        TextButton(onClick = { playTrack(index); showQueue = false }) {
                            Text("${index + 1}. ${track.title}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showQueue = false }) { Text("Close") } }
        )
    }

    if (trackToAdd != null) {
        AlertDialog(
            onDismissRequest = { trackToAdd = null },
            title = { Text("Add to playlist") },
            text = {
                Column {
                    playlists.forEach { name ->
                        TextButton(onClick = { addTrackToPlaylist(name, trackToAdd!!) }) { Text(name) }
                    }
                    OutlinedTextField(value = newPlaylistName, onValueChange = { newPlaylistName = it }, label = { Text("New playlist name") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = newPlaylistName.trim()
                    if (name.isNotEmpty()) {
                        playlists = playlists + name
                        prefs.edit().putStringSet("playlists", playlists).apply()
                        addTrackToPlaylist(name, trackToAdd!!)
                        newPlaylistName = ""
                    }
                }) { Text("Create & add") }
            },
            dismissButton = { TextButton(onClick = { trackToAdd = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(value, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String, action: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(message, color = Muted, fontSize = 13.sp)
        Button(onClick = action, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)) { Text("Try again / Allow access") }
    }
}

@Composable
private fun TrackRow(track: Track, playing: Boolean, liked: Boolean, onPlay: () -> Unit, onLike: () -> Unit, onAdd: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(if (playing) Color(0xFF252B32) else Color.Transparent)
            .clickable(onClick = onPlay).padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(Color(0xFF6A5732), Color(0xFF283444)))), contentAlignment = Alignment.Center) {
            Text("♫", color = Gold, fontSize = 23.sp)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(track.title, color = if (playing) Gold else Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${track.artist}  ·  ${track.album}", color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        TextButton(onClick = onLike, contentPadding = PaddingValues(4.dp)) { Text(if (liked) "♥" else "♡", color = if (liked) Gold else Muted, fontSize = 20.sp) }
        TextButton(onClick = onAdd, contentPadding = PaddingValues(4.dp)) { Text("+", color = Muted, fontSize = 21.sp) }
    }
}

@Composable
private fun MiniPlayer(
    title: String, artist: String, playing: Boolean, position: Long, duration: Long,
    onPlayPause: () -> Unit, onNext: () -> Unit, onPrevious: () -> Unit, onSeek: (Float) -> Unit, onQueue: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202832)), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Column(Modifier.padding(horizontal = 15.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(artist, color = Muted, fontSize = 11.sp, maxLines = 1)
                }
                TextButton(onClick = onPrevious) { Text("◀|", color = Color.White) }
                TextButton(onClick = onPlayPause) { Text(if (playing) "Ⅱ" else "▶", color = Gold, fontSize = 21.sp) }
                TextButton(onClick = onNext) { Text("|▶", color = Color.White) }
                TextButton(onClick = onQueue) { Text("≡", color = Muted, fontSize = 20.sp) }
            }
            Slider(
                value = if (duration > 0) position.coerceIn(0L, duration).toFloat() else 0f,
                onValueChange = onSeek, valueRange = 0f..(duration.coerceAtLeast(1L).toFloat()),
                colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(position), color = Muted, fontSize = 10.sp)
                Text(formatTime(duration), color = Muted, fontSize = 10.sp)
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%d:%02d", total / 60, total % 60)
}
