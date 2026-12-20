package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.theme.UchqunTheme
import kotlinx.coroutines.delay

enum class PickerTab(val label: String) {
    EMOJI("Emoji"),
    GIF("GIF"),
    STICKER("Stiker")
}

private data class EmojiCategory(val icon: String, val name: String, val emojis: List<String>)

private val EMOJI_CATEGORIES = listOf(
    EmojiCategory(
        "😀", "Kulgi",
        listOf(
            "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂",
            "🙂", "😉", "😊", "😇", "🥰", "😍", "🤩", "😘",
            "😗", "😚", "😋", "😛", "😜", "🤪", "😝", "🤗",
            "🤭", "🤫", "🤔", "🤐", "🤨", "😐", "😑", "😶",
            "😏", "😒", "🙄", "😬", "😌", "😔", "😪", "😴",
            "😷", "🤒", "🤕", "🤢", "🤧", "🥵", "🥶", "😵",
            "🤯", "🤠", "🥳", "😎", "🤓", "🧐", "😕", "😟",
            "🙁", "😮", "😯", "😲", "😳", "🥺", "😢", "😭",
            "😱", "😖", "😣", "😞", "😓", "😩", "😫", "😤",
            "😡", "😠", "🤬", "😈", "💀", "💩", "🤡", "👻"
        )
    ),
    EmojiCategory(
        "👋", "Qo‘l",
        listOf(
            "👋", "🤚", "🖐️", "✋", "👌", "🤏", "✌️", "🤞",
            "🤟", "🤘", "🤙", "👈", "👉", "👆", "👇", "☝️",
            "👍", "👎", "✊", "👊", "🤛", "🤜", "👏", "🙌",
            "👐", "🤲", "🤝", "🙏", "💪", "🫶", "🫡", "✍️"
        )
    ),
    EmojiCategory(
        "❤️", "Yurak",
        listOf(
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
            "💔", "❣️", "💕", "💞", "💓", "💗", "💖", "💘",
            "💝", "💟", "🔥", "✨", "⭐", "🌟", "💫", "💯",
            "🎉", "🎊", "🎁", "🎈", "🏆", "👑", "💎", "🌹"
        )
    ),
    EmojiCategory(
        "🐱", "Tabiat",
        listOf(
            "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼",
            "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🙈",
            "🙉", "🙊", "🐔", "🐧", "🐦", "🦅", "🦉", "🐺",
            "🦄", "🐝", "🦋", "🌸", "🌺", "🌻", "🌷", "🌈",
            "☀️", "🌙", "⚡", "❄️", "🌊", "🍀", "🍁", "🌴"
        )
    ),
    EmojiCategory(
        "🍔", "Taom",
        listOf(
            "🍏", "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇",
            "🍓", "🍒", "🍑", "🥭", "🍍", "🥑", "🍅", "🌽",
            "🍕", "🍔", "🍟", "🌭", "🥪", "🌮", "🍜", "🍣",
            "🍩", "🍪", "🎂", "🍰", "🍫", "🍿", "☕", "🍵"
        )
    ),
    EmojiCategory(
        "⚽", "Faol",
        listOf(
            "⚽", "🏀", "🏈", "⚾", "🎾", "🏐", "🏓", "🥊",
            "🎯", "🎮", "🎲", "🎵", "🎶", "🎧", "🎤", "🎸",
            "🎬", "📷", "📱", "💻", "⌚", "🚀", "✈️", "🚗",
            "🏍️", "🏠", "🕌", "💡", "🔑", "💰", "⏰", "✅"
        )
    )
)

@Composable
fun EmojiGifStickerPanel(
    chatId: String,
    api: UchqunApiClient,
    stickerRecent: List<StickerItem>,
    stickerSets: List<StickerSetInfo>,
    activeStickerSet: List<StickerItem>,
    onSelectStickerSet: (String?) -> Unit,
    onInsertEmoji: (String) -> Unit,
    onSendEmojiNow: (String) -> Unit,
    onBackspace: () -> Unit,
    onSendSticker: (String) -> Unit,
    onSendGif: (fromChatId: String, msgId: Int) -> Unit,
    onPickMedia: () -> Unit,
) {
    val ext = UchqunTheme.colors
    var activeTab by remember { mutableStateOf(PickerTab.EMOJI) }
    var selectedCat by remember { mutableStateOf(0) }
    var selectedSetId by remember { mutableStateOf<String?>(null) }
    var recentEmojis by remember {
        mutableStateOf(listOf("👋", "❤️", "🔥", "😂", "👍", "🙏", "😍", "🥰", "👏", "🎉", "😢", "✨"))
    }
    var previewEmoji by remember { mutableStateOf<String?>(null) }

    // GIFs loaded from Saved Messages + current chat
    var gifItems by remember { mutableStateOf<List<Pair<String, SharedMediaItem>>>(emptyList()) }
    var gifsLoading by remember { mutableStateOf(false) }

    LaunchedEffect(activeTab, chatId) {
        if (activeTab == PickerTab.GIF && gifItems.isEmpty()) {
            gifsLoading = true
            val fromMe = runCatching { api.getSharedMedia("me", "gif").map { "me" to it } }.getOrDefault(emptyList())
            val fromChat = if (chatId != "me") {
                runCatching { api.getSharedMedia(chatId, "gif").map { chatId to it } }.getOrDefault(emptyList())
            } else emptyList()
            val seen = mutableSetOf<Int>()
            gifItems = (fromChat + fromMe).filter { seen.add(it.second.id) }
            gifsLoading = false
        }
    }

    fun recordRecent(e: String) {
        recentEmojis = (listOf(e) + recentEmojis.filterNot { it == e }).take(16)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(292.dp)
            .background(UchqunTheme.colors.glassSurfaceStrong)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.6.dp)

            // Top Switcher: Emoji | GIF | Stiker
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PickerTab.entries.forEach { tab ->
                    val sel = activeTab == tab
                    val icon = when (tab) {
                        PickerTab.EMOJI -> Icons.Default.SentimentSatisfiedAlt
                        PickerTab.GIF -> Icons.Default.Gif
                        PickerTab.STICKER -> Icons.Default.StickyNote2
                    }
                    Surface(
                        onClick = { activeTab = tab; previewEmoji = null },
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) ext.accentSoft else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .testTag("picker_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                icon,
                                contentDescription = tab.label,
                                tint = if (sel) ext.accent else ext.subtleText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                tab.label,
                                fontSize = 13.sp,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                color = if (sel) ext.accent else ext.subtleText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)

            // Animated Tab Content
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
                label = "picker_tab_anim",
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { tab ->
                when (tab) {
                    PickerTab.EMOJI -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Category Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FilterChip(
                                    selected = selectedCat == -1,
                                    onClick = { selectedCat = -1 },
                                    label = { Text("🕘", fontSize = 14.sp) },
                                    modifier = Modifier.heightIn(min = 34.dp)
                                )
                                EMOJI_CATEGORIES.forEachIndexed { idx, cat ->
                                    FilterChip(
                                        selected = selectedCat == idx,
                                        onClick = { selectedCat = idx },
                                        label = { Text(cat.icon, fontSize = 14.sp) },
                                        modifier = Modifier.heightIn(min = 34.dp)
                                    )
                                }
                            }
                            val shownEmojis = if (selectedCat == -1) recentEmojis else EMOJI_CATEGORIES[selectedCat].emojis
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(8),
                                    contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 2.dp, bottom = 46.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(shownEmojis) { em ->
                                        var pressed by remember { mutableStateOf(false) }
                                        val sc by animateFloatAsState(
                                            targetValue = if (pressed) 1.38f else 1f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            ),
                                            label = "em_scale"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .pointerInput(em) {
                                                    detectTapGestures(
                                                        onPress = {
                                                            pressed = true
                                                            tryAwaitRelease()
                                                            pressed = false
                                                        },
                                                        onTap = {
                                                            recordRecent(em)
                                                            onInsertEmoji(em)
                                                        },
                                                        onLongPress = {
                                                            recordRecent(em)
                                                            previewEmoji = em
                                                        }
                                                    )
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = em,
                                                fontSize = 24.sp,
                                                modifier = Modifier.graphicsLayer(scaleX = sc, scaleY = sc)
                                            )
                                        }
                                    }
                                }
                                // Floating backspace + hint row
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                                        .padding(horizontal = 12.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Animatsiya uchun emojini bosib turing",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.subtleText,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = onBackspace, modifier = Modifier.size(44.dp)) {
                                        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "O‘chirish", tint = ext.subtleText, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }

                    PickerTab.GIF -> {
                        if (gifsLoading) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                            }
                        } else if (gifItems.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("🎬", fontSize = 36.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Bu chatda yoki Saqlanganlarda GIF yo‘q",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.subtleText,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(10.dp))
                                FilledTonalButton(onClick = onPickMedia) {
                                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Galereyadan tanlash")
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                contentPadding = PaddingValues(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(gifItems, key = { "${it.first}_${it.second.id}" }) { (fromChat, item) ->
                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(1.25f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable { onSendGif(fromChat, item.id) }
                                    ) {
                                        AsyncImage(
                                            model = api.thumbUrl(fromChat, item.id),
                                            contentDescription = "GIF",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.align(Alignment.BottomStart).padding(5.dp)
                                        ) {
                                            Text("GIF", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    PickerTab.STICKER -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedSetId == null,
                                    onClick = { selectedSetId = null; onSelectStickerSet(null) },
                                    label = { Text("Yaqinda", fontSize = 12.sp) }
                                )
                                stickerSets.take(10).forEach { set ->
                                    FilterChip(
                                        selected = selectedSetId == set.id,
                                        onClick = { selectedSetId = set.id; onSelectStickerSet(set.id) },
                                        label = { Text(set.title.take(12), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                    )
                                }
                            }
                            if (activeStickerSet.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Stikerlar yuklanmoqda yoki topilmadi", color = ext.subtleText, style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(4),
                                    contentPadding = PaddingValues(8.dp),
                                    modifier = Modifier.weight(1f).fillMaxWidth()
                                ) {
                                    items(activeStickerSet, key = { it.id }) { st ->
                                        var failed by remember(st.id) { mutableStateOf(false) }
                                        Box(
                                            modifier = Modifier
                                                .aspectRatio(1f)
                                                .padding(4.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onSendSticker(st.id) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (failed) {
                                                Text(st.alt.ifBlank { "🎭" }, fontSize = 36.sp)
                                            } else {
                                                AsyncImage(
                                                    model = api.stickerUrl(st.id),
                                                    contentDescription = st.alt,
                                                    onError = { failed = true },
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Animated Emoji Long-Press Preview Popup
        AnimatedVisibility(
            visible = previewEmoji != null,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val em = previewEmoji.orEmpty()
            val inf = rememberInfiniteTransition(label = "em_bounce")
            val scale by inf.animateFloat(
                initialValue = 0.94f,
                targetValue = 1.16f,
                animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
                label = "sc"
            )
            val rot by inf.animateFloat(
                initialValue = -7f,
                targetValue = 7f,
                animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
                label = "rt"
            )
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = UchqunTheme.colors.glassSurfaceStrong,
                border = BorderStroke(1.dp, ext.accent.copy(alpha = 0.35f)),
                shadowElevation = 10.dp,
                modifier = Modifier.clickable { previewEmoji = null }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = em,
                        fontSize = 66.sp,
                        modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale, rotationZ = rot)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onInsertEmoji(em); previewEmoji = null },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Qo‘shish", fontSize = 12.sp) }
                        Button(
                            onClick = { onSendEmojiNow(em); previewEmoji = null },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Yuborish", fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}
