package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.I18n
import com.example.data.MusicTrack
import com.example.data.PlayerState
import com.example.ui.MainUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.formatDuration
import com.example.ui.theme.UchqunTheme

@Composable
fun MusicScreen(
    state: MainUiState,
    strings: I18n.Strings,
    playerState: PlayerState,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onPlay: (MusicTrack, List<MusicTrack>) -> Unit,
    onSave: (MusicTrack) -> Unit,
    onOpenPlayer: () -> Unit,
) {
    val ext = UchqunTheme.colors
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(0) } // 0=search, 1=saved

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back) }
            Text(strings.music, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            if (playerState.isActive) {
                IconButton(onClick = onOpenPlayer) { Icon(Icons.Default.GraphicEq, contentDescription = null, tint = ext.accent) }
            }
        }

        Row(modifier = Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text(strings.musicResults) })
            FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text(strings.musicSaved) })
        }

        if (tab == 0) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it; onSearch(it) },
                placeholder = { Text(strings.musicSearchHint) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).testTag("music_search_input")
            )
            val combined = state.musicResults + state.musicBotResults
            if (state.musicLoading && combined.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(combined, key = { "${it.source}_${it.chat}_${it.msg}_${it.key}" }) { track ->
                    MusicTrackRow(track, playerState.current?.title == track.title && playerState.isPlaying, onPlay = { onPlay(track, combined) }, onSave = { onSave(track) })
                }
                if (!state.musicLoading && combined.isEmpty() && query.length >= 2) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(strings.nothingFound, color = ext.subtleText)
                        }
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.musicSaved, key = { "sv_${it.chat}_${it.msg}_${it.key}" }) { track ->
                    MusicTrackRow(track, playerState.current?.msg == track.msg && playerState.isPlaying, onPlay = { onPlay(track, state.musicSaved) }, onSave = { onSave(track) })
                }
                if (state.musicSaved.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(strings.nothingFound, color = ext.subtleText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicTrackRow(
    track: MusicTrack,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onSave: () -> Unit,
) {
    val ext = UchqunTheme.colors
    GlassCard(cornerRadius = 18.dp, onClick = onPlay) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = if (isPlaying) ext.accent else ext.accentSoft,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = if (isPlaying) Color.White else ext.accent
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(track.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = listOfNotNull(
                        track.artist.takeIf { it.isNotBlank() },
                        if (track.dur > 0) formatDuration(track.dur) else null,
                        if (track.bot.isNotBlank()) "@${track.bot}" else null
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onSave) {
                Icon(
                    if (track.saved) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Save",
                    tint = if (track.saved) Color(0xFFEAB308) else ext.subtleText
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicPlayerSheet(
    playerState: PlayerState,
    onTogglePlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onSkipBy: (Int) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onCycleSpeed: () -> Unit,
    onStop: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = UchqunTheme.colors
    val track = playerState.current ?: return

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(120.dp).clip(RoundedCornerShape(30.dp))
                    .background(Brush.linearGradient(listOf(ext.accent, Color(0xFF06B6D4)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(56.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(track.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist.ifBlank { "Uchqun Music" }, color = ext.subtleText, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))

            val total = playerState.durationMs.coerceAtLeast(1)
            Slider(
                value = playerState.positionMs.toFloat().coerceIn(0f, total.toFloat()),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..total.toFloat(),
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDuration(playerState.positionMs / 1000), fontSize = 12.sp, color = ext.subtleText)
                Text(formatDuration(total / 1000), fontSize = 12.sp, color = ext.subtleText)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onCycleSpeed) { Text("${playerState.speed}x", fontWeight = FontWeight.Bold) }
                IconButton(onClick = onPrev) { Icon(Icons.Default.SkipPrevious, contentDescription = "Previous") }
                IconButton(onClick = { onSkipBy(-10_000) }) { Icon(Icons.Default.Replay10, contentDescription = "-10s") }
                Surface(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    color = ext.accent,
                    modifier = Modifier.size(62.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (playerState.isBuffering) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Icon(
                                if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause", tint = Color.White, modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = { onSkipBy(10_000) }) { Icon(Icons.Default.Forward10, contentDescription = "+10s") }
                IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, contentDescription = "Next") }
                IconButton(onClick = { onStop(); onDismiss() }) { Icon(Icons.Default.Stop, contentDescription = "Stop") }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
