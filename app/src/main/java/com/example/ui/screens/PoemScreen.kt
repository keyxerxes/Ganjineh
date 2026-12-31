package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.local.ReaderSettings
import com.example.domain.model.PoemBlock
import com.example.domain.model.PoemComment
import com.example.domain.model.PoemDetail
import com.example.domain.model.RecitationTrack
import com.example.domain.model.SearchResultItem
import com.example.domain.model.VerseLayoutType
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.OrnamentalDivider
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.VazirmatnFontFamily
import com.example.ui.viewmodel.PoemContentState
import com.example.ui.viewmodel.PoemScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoemScreen(
    uiState: PoemScreenState,
    readerSettings: ReaderSettings,
    onBack: () -> Unit,
    onNavigatePoem: (Int) -> Unit,
    onToggleFavorite: () -> Unit,
    onSaveNote: (String) -> Unit,
    onPlayRecitation: (RecitationTrack) -> Unit,
    onToggleAudioPlayPause: () -> Unit,
    onSeekAudio: (Long) -> Unit,
    onStopAudio: () -> Unit,
    onLoadSimilarPoems: () -> Unit,
    onOpenAppearanceSettings: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val successPoem = (uiState.content as? PoemContentState.Success)?.poem
    var showNoteDialog by remember { mutableStateOf(false) }
    var copiedNotice by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    if (successPoem != null) {
                        Column {
                            Text(
                                text = successPoem.poetName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (successPoem.categoryTitle.isNotBlank()) {
                                Text(
                                    text = successPoem.categoryTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "مطالعه شعر",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("poem_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                },
                actions = {
                    if (successPoem != null) {
                        IconButton(
                            onClick = { showNoteDialog = true },
                            modifier = Modifier.testTag("poem_note_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EditNote,
                                contentDescription = "یادداشت شخصی"
                            )
                        }
                        IconButton(
                            onClick = { shareText(context, "${successPoem.fullTitle}\n\n${successPoem.plainText}") },
                            modifier = Modifier.testTag("poem_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "اشتراک‌گذاری شعر"
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenAppearanceSettings,
                        modifier = Modifier.testTag("poem_appearance_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = "تنظیمات مطالعه"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )

            AnimatedVisibility(visible = copiedNotice != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = copiedNotice.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        TextButton(onClick = { copiedNotice = null }) {
                            Text("بستن")
                        }
                    }
                }
            }

            // Active Audio Player Bar
            if (successPoem != null && uiState.audioState.poemId == successPoem.id && uiState.audioState.track != null) {
                AudioPlayerBar(
                    audioState = uiState.audioState,
                    onTogglePlayPause = onToggleAudioPlayPause,
                    onSeek = onSeekAudio,
                    onStop = onStopAudio
                )
            }

            when (val content = uiState.content) {
                is PoemContentState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text("در حال بارگذاری ابیات...")
                        }
                    }
                }
                is PoemContentState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ErrorRetryCard(message = content.message, onRetry = onRetry)
                    }
                }
                is PoemContentState.Success -> {
                    val poem = content.poem
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        PoemDetailContent(
                            poem = poem,
                            settings = readerSettings,
                            personalNote = uiState.favoriteEntry?.personalNote.orEmpty(),
                            activeCoupletIndex = if (uiState.audioState.poemId == poem.id) {
                                uiState.audioState.activeCoupletIndex
                            } else null,
                            activeTrackId = if (uiState.audioState.poemId == poem.id) {
                                uiState.audioState.track?.id
                            } else null,
                            isAudioPlaying = uiState.audioState.isPlaying,
                            similarPoems = uiState.similarPoems,
                            isLoadingSimilar = uiState.isLoadingSimilar,
                            onCopyCouplet = { text ->
                                copyToClipboard(context, text)
                                copiedNotice = "بیت در حافظه کپی شد"
                            },
                            onShareCouplet = { text ->
                                shareText(context, "$text\n— ${poem.poetName}")
                            },
                            onPlayRecitation = onPlayRecitation,
                            onNavigatePoem = onNavigatePoem,
                            onLoadSimilarPoems = onLoadSimilarPoems,
                            onEditNote = { showNoteDialog = true },
                            modifier = Modifier.widthIn(max = 840.dp)
                        )
                    }
                }
            }
        }

        // Sleek Floating Bottom Reader Action Bar
        if (successPoem != null) {
            val isThisPoemPlaying = uiState.audioState.poemId == successPoem.id && uiState.audioState.isPlaying
            val hasRecitations = successPoem.recitations.isNotEmpty()
            FloatingReaderBar(
                canGoPrev = successPoem.prevPoemId != null,
                canGoNext = successPoem.nextPoemId != null,
                isFavorite = uiState.isFavorite,
                hasAudio = hasRecitations,
                isAudioPlaying = isThisPoemPlaying,
                onPrev = { successPoem.prevPoemId?.let(onNavigatePoem) },
                onNext = { successPoem.nextPoemId?.let(onNavigatePoem) },
                onToggleFavorite = onToggleFavorite,
                onToggleAudio = {
                    if (uiState.audioState.poemId == successPoem.id && uiState.audioState.track != null) {
                        onToggleAudioPlayPause()
                    } else {
                        successPoem.recitations.firstOrNull()?.let(onPlayRecitation)
                    }
                },
                onOpenAppearance = onOpenAppearanceSettings,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            )
        }
    }

    if (showNoteDialog && successPoem != null) {
        PersonalNoteDialog(
            initialNote = uiState.favoriteEntry?.personalNote.orEmpty(),
            onDismiss = { showNoteDialog = false },
            onSave = { note ->
                onSaveNote(note)
                showNoteDialog = false
            }
        )
    }
}

@Composable
private fun FloatingReaderBar(
    canGoPrev: Boolean,
    canGoNext: Boolean,
    isFavorite: Boolean,
    hasAudio: Boolean,
    isAudioPlaying: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleAudio: () -> Unit,
    onOpenAppearance: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.widthIn(max = 380.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 10.dp,
        tonalElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onPrev,
                enabled = canGoPrev,
                modifier = Modifier.testTag("prev_poem_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "شعر قبلی"
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("poem_favorite_button")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = if (isFavorite) "حذف از علاقه‌مندی‌ها" else "افزودن به علاقه‌مندی‌ها",
                    tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                )
            }

            if (hasAudio) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onToggleAudio,
                        modifier = Modifier.testTag("floating_audio_button")
                    ) {
                        Icon(
                            imageVector = if (isAudioPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "پخش خوانش صوتی",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            IconButton(
                onClick = onOpenAppearance,
                modifier = Modifier.testTag("floating_appearance_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Palette,
                    contentDescription = "قلم و تم"
                )
            }

            IconButton(
                onClick = onNext,
                enabled = canGoNext,
                modifier = Modifier.testTag("next_poem_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "شعر بعدی"
                )
            }
        }
    }
}

@Composable
private fun PoemDetailContent(
    poem: PoemDetail,
    settings: ReaderSettings,
    personalNote: String,
    activeCoupletIndex: Int?,
    activeTrackId: Int?,
    isAudioPlaying: Boolean,
    similarPoems: List<SearchResultItem>,
    isLoadingSimilar: Boolean,
    onCopyCouplet: (String) -> Unit,
    onShareCouplet: (String) -> Unit,
    onPlayRecitation: (RecitationTrack) -> Unit,
    onNavigatePoem: (Int) -> Unit,
    onLoadSimilarPoems: () -> Unit,
    onEditNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val poemFontFamily = if (settings.useClassicSerifForPoetry) AmiriFontFamily else VazirmatnFontFamily
    var selectedCoupletForMenu by remember { mutableStateOf<PoemBlock?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sanctuary Title Block
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (poem.isDownloaded) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "موجود در حافظه آفلاین",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                Text(
                    text = poem.title,
                    fontFamily = AmiriFontFamily,
                    fontSize = 26.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = poem.fullTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                OrnamentalDivider(modifier = Modifier.padding(horizontal = 36.dp))
            }
        }

        // Poem Couplets Manuscript Card
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp)
                ) {
                    val useWideCouplets = settings.sideBySideCouplets && maxWidth >= 520.dp
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        poem.blocks.forEachIndexed { idx, block ->
                            val isHighlighted = activeCoupletIndex != null && activeCoupletIndex == block.coupletIndex
                            val bgColor by animateColorAsState(
                                targetValue = if (isHighlighted) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    Color.Transparent
                                },
                                label = "coupletHighlight"
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bgColor)
                                    .clickable { selectedCoupletForMenu = block }
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                when (block.layoutType) {
                                    VerseLayoutType.HEMIS_PAIR -> {
                                        if (useWideCouplets) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (settings.showCoupletNumbers) {
                                                    Text(
                                                        text = (idx + 1).toPersianDigits(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.tertiary,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.width(28.dp)
                                                    )
                                                }
                                                Text(
                                                    text = block.firstText,
                                                    fontFamily = poemFontFamily,
                                                    fontSize = settings.poemFontSizeSp.sp,
                                                    lineHeight = (settings.poemFontSizeSp * 1.85f).sp,
                                                    modifier = Modifier.weight(1f),
                                                    textAlign = TextAlign.Start
                                                )
                                                Spacer(modifier = Modifier.width(18.dp))
                                                Text(
                                                    text = block.secondText.orEmpty(),
                                                    fontFamily = poemFontFamily,
                                                    fontSize = settings.poemFontSizeSp.sp,
                                                    lineHeight = (settings.poemFontSizeSp * 1.85f).sp,
                                                    modifier = Modifier.weight(1f),
                                                    textAlign = TextAlign.Start
                                                )
                                            }
                                        } else {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                if (settings.showCoupletNumbers) {
                                                    Text(
                                                        text = (idx + 1).toPersianDigits(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.tertiary,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier
                                                            .padding(top = 10.dp)
                                                            .width(24.dp)
                                                    )
                                                }
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = block.firstText,
                                                        fontFamily = poemFontFamily,
                                                        fontSize = settings.poemFontSizeSp.sp,
                                                        lineHeight = (settings.poemFontSizeSp * 1.85f).sp,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        textAlign = TextAlign.Start
                                                    )
                                                    if (!block.secondText.isNullOrBlank()) {
                                                        Text(
                                                            text = block.secondText,
                                                            fontFamily = poemFontFamily,
                                                            fontSize = settings.poemFontSizeSp.sp,
                                                            lineHeight = (settings.poemFontSizeSp * 1.85f).sp,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(start = 18.dp),
                                                            textAlign = TextAlign.End
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    VerseLayoutType.CENTERED_PAIR -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = block.firstText,
                                                fontFamily = poemFontFamily,
                                                fontSize = settings.poemFontSizeSp.sp,
                                                lineHeight = (settings.poemFontSizeSp * 1.85f).sp,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = TextAlign.Center
                                            )
                                            if (!block.secondText.isNullOrBlank()) {
                                                Text(
                                                    text = block.secondText,
                                                    fontFamily = poemFontFamily,
                                                    fontSize = settings.poemFontSizeSp.sp,
                                                    lineHeight = (settings.poemFontSizeSp * 1.85f).sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                    VerseLayoutType.SINGLE_LINE -> {
                                        Text(
                                            text = block.firstText,
                                            fontFamily = poemFontFamily,
                                            fontSize = settings.poemFontSizeSp.sp,
                                            lineHeight = (settings.poemFontSizeSp * 1.85f).sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    VerseLayoutType.PROSE_PARAGRAPH -> {
                                        Text(
                                            text = block.firstText,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = (settings.poemFontSizeSp - 1f).coerceAtLeast(14f).sp,
                                                lineHeight = (settings.poemFontSizeSp * 1.9f).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                            if (idx < poem.blocks.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Personal Note Card
        if (personalNote.isNotBlank()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onEditNote)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "یادداشت شخصی شما",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = personalNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Audio Recitations Section
        if (poem.recitations.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "خوانش‌های صوتی (${poem.recitations.size.toPersianDigits()})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        poem.recitations.forEach { track ->
                            val isThisPlaying = activeTrackId == track.id && isAudioPlaying
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isThisPlaying) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPlayRecitation(track) }
                                    .testTag("recitation_row_${track.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isThisPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = "پخش خوانش",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.artist,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = track.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Prosody / Metre / Rhyme / Summary Info
        if (!poem.metre.isNullOrBlank() || !poem.rhymeLetters.isNullOrBlank() || !poem.poemFormat.isNullOrBlank() || !poem.poemSummary.isNullOrBlank()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "اطلاعات ادبی و عروضی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        poem.poemFormat?.takeIf { it.isNotBlank() }?.let {
                            MetaInfoRow(label = "قالب شعر:", value = it)
                        }
                        poem.metre?.takeIf { it.isNotBlank() }?.let {
                            MetaInfoRow(label = "وزن:", value = it)
                        }
                        poem.rhymeLetters?.takeIf { it.isNotBlank() }?.let {
                            MetaInfoRow(label = "قافیه:", value = it)
                        }
                        poem.sourceName?.takeIf { it.isNotBlank() }?.let {
                            MetaInfoRow(label = "منبع:", value = it)
                        }
                        poem.poemSummary?.takeIf { it.isNotBlank() }?.let { summary ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "خلاصه و برگردان:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        if (!poem.metre.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = onLoadSimilarPoems,
                                enabled = !isLoadingSimilar,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("load_similar_poems_button")
                            ) {
                                if (isLoadingSimilar) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text("نمایش اشعار هم‌وزن و هم‌قافیه")
                            }
                        }

                        if (similarPoems.isNotEmpty()) {
                            HorizontalDivider()
                            Text(
                                text = "اشعار هم‌وزن (${similarPoems.size.toPersianDigits()})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            similarPoems.take(8).forEach { sim ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigatePoem(sim.poemId) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = sim.fullTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (sim.excerpt.isNotBlank()) {
                                            Text(
                                                text = sim.excerpt,
                                                fontFamily = AmiriFontFamily,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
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

        // Ganjoor Comments / Hashiyeh
        if (poem.comments.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FormatQuote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "حاشیه‌ها (${poem.comments.size.toPersianDigits()})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        poem.comments.forEach { comment ->
                            CommentCard(comment = comment)
                        }
                    }
                }
            }
        }
    }

    selectedCoupletForMenu?.let { block ->
        val fullCoupletText = if (!block.secondText.isNullOrBlank()) {
            "${block.firstText}\n${block.secondText}"
        } else {
            block.firstText
        }
        AlertDialog(
            onDismissRequest = { selectedCoupletForMenu = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text("عملیات روی بیت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = fullCoupletText,
                    fontFamily = poemFontFamily,
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    shape = RoundedCornerShape(50),
                    onClick = {
                        onCopyCouplet(fullCoupletText)
                        selectedCoupletForMenu = null
                    }
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("کپی بیت")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onShareCouplet(fullCoupletText)
                        selectedCoupletForMenu = null
                    }
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("اشتراک‌گذاری")
                }
            }
        )
    }
}

@Composable
private fun MetaInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CommentCard(comment: PoemComment) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = comment.authorName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (comment.date.isNotBlank()) {
                    Text(
                        text = comment.date.toPersianDigits(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (!comment.coupletSummary.isNullOrBlank()) {
                Text(
                    text = "درباره: ${comment.coupletSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = comment.text,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun AudioPlayerBar(
    audioState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onStop: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 4.dp,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onTogglePlayPause) {
                    if (audioState.isBuffering) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "پخش یا توقف"
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = audioState.track?.artist ?: "خوانش صوتی",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = audioState.errorMessage
                            ?: "${formatDuration(audioState.positionMs)} / ${formatDuration(audioState.durationMs)}".toPersianDigits(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (audioState.errorMessage != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        }
                    )
                }
                IconButton(onClick = onStop) {
                    Icon(imageVector = Icons.Filled.Stop, contentDescription = "توقف کامل")
                }
            }
            if (audioState.durationMs > 0) {
                Slider(
                    value = audioState.positionMs.toFloat().coerceIn(0f, audioState.durationMs.toFloat()),
                    onValueChange = { onSeek(it.toLong()) },
                    valueRange = 0f..audioState.durationMs.toFloat(),
                    modifier = Modifier.height(24.dp)
                )
            }
        }
    }
}

@Composable
private fun PersonalNoteDialog(
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var noteText by remember { mutableStateOf(initialNote) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("یادداشت شخصی برای این شعر", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = { Text("برداشت یا یادداشت خود را بنویسید...") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("personal_note_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(noteText) },
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("save_note_button")
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Ganjineh Verse", text))
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری شعر"))
}
