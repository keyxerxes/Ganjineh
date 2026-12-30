package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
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

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = successPoem?.title ?: "در حال بارگذاری شعر...",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (successPoem != null) {
                        Text(
                            text = buildString {
                                append(successPoem.poetName)
                                if (successPoem.categoryTitle.isNotBlank()) {
                                    append(" • ")
                                    append(successPoem.categoryTitle)
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("poem_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (uiState.isFavorite) "حذف از علاقه‌مندی‌ها" else "افزودن به علاقه‌مندی‌ها",
                            tint = if (uiState.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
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
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = copiedNotice.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    TextButton(onClick = { copiedNotice = null }) {
                        Text("بستن")
                    }
                }
            }
        }

        // Active Audio Player Banner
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Classic Poem Header Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = poem.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = poem.fullTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (poem.isDownloaded) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "ذخیره‌شده برای مطالعه آفلاین",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // Poem Couplets & Verses
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 18.dp)
                ) {
                    val useWideCouplets = settings.sideBySideCouplets && maxWidth >= 520.dp
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        poem.blocks.forEachIndexed { idx, block ->
                            val isHighlighted = activeCoupletIndex != null && activeCoupletIndex == block.coupletIndex
                            val bgColor = if (isHighlighted) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bgColor)
                                    .clickable { selectedCoupletForMenu = block }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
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
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.width(26.dp)
                                                    )
                                                }
                                                Text(
                                                    text = block.firstText,
                                                    fontFamily = poemFontFamily,
                                                    fontSize = settings.poemFontSizeSp.sp,
                                                    lineHeight = (settings.poemFontSizeSp * 1.75f).sp,
                                                    modifier = Modifier.weight(1f),
                                                    textAlign = TextAlign.Start
                                                )
                                                Spacer(modifier = Modifier.width(16.dp))
                                                Text(
                                                    text = block.secondText.orEmpty(),
                                                    fontFamily = poemFontFamily,
                                                    fontSize = settings.poemFontSizeSp.sp,
                                                    lineHeight = (settings.poemFontSizeSp * 1.75f).sp,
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
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier
                                                            .padding(top = 8.dp)
                                                            .width(24.dp)
                                                    )
                                                }
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = block.firstText,
                                                        fontFamily = poemFontFamily,
                                                        fontSize = settings.poemFontSizeSp.sp,
                                                        lineHeight = (settings.poemFontSizeSp * 1.75f).sp,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        textAlign = TextAlign.Start
                                                    )
                                                    if (!block.secondText.isNullOrBlank()) {
                                                        Text(
                                                            text = block.secondText,
                                                            fontFamily = poemFontFamily,
                                                            fontSize = settings.poemFontSizeSp.sp,
                                                            lineHeight = (settings.poemFontSizeSp * 1.75f).sp,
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
                                                lineHeight = (settings.poemFontSizeSp * 1.75f).sp,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = TextAlign.Center
                                            )
                                            if (!block.secondText.isNullOrBlank()) {
                                                Text(
                                                    text = block.secondText,
                                                    fontFamily = poemFontFamily,
                                                    fontSize = settings.poemFontSizeSp.sp,
                                                    lineHeight = (settings.poemFontSizeSp * 1.75f).sp,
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
                                            lineHeight = (settings.poemFontSizeSp * 1.75f).sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    VerseLayoutType.PROSE_PARAGRAPH -> {
                                        Text(
                                            text = block.firstText,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = (settings.poemFontSizeSp - 1f).coerceAtLeast(14f).sp,
                                                lineHeight = (settings.poemFontSizeSp * 1.8f).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                            if (idx < poem.blocks.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Personal Offline Note
        if (personalNote.isNotBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.clickable(onClick = onEditNote)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "یادداشت شخصی شما",
                            style = MaterialTheme.typography.labelLarge,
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

        // Next / Previous Poem Navigation (like Ganjoor.net)
        if (poem.prevPoemId != null || poem.nextPoemId != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (poem.prevPoemId != null) {
                        OutlinedButton(
                            onClick = { onNavigatePoem(poem.prevPoemId) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prev_poem_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = poem.prevPoemTitle ?: "شعر قبلی",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    if (poem.nextPoemId != null) {
                        OutlinedButton(
                            onClick = { onNavigatePoem(poem.nextPoemId) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("next_poem_button")
                        ) {
                            Text(
                                text = poem.nextPoemTitle ?: "شعر بعدی",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Audio Recitations Section (Avaye Ganjoor)
        if (poem.recitations.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "خوانش‌های صوتی (${poem.recitations.size.toPersianDigits()})",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        poem.recitations.forEach { track ->
                            val isThisPlaying = activeTrackId == track.id && isAudioPlaying
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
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
                                    Icon(
                                        imageVector = if (isThisPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = "پخش خوانش",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.artist,
                                            style = MaterialTheme.typography.titleSmall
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "اطلاعات ادبی و عروضی",
                            style = MaterialTheme.typography.titleMedium,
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
                                style = MaterialTheme.typography.labelLarge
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
                                Text("نمایش اشعار هم‌وزن و هم‌قافیه در گنجور")
                            }
                        }

                        if (similarPoems.isNotEmpty()) {
                            HorizontalDivider()
                            Text(
                                text = "اشعار هم‌وزن (${similarPoems.size.toPersianDigits()})",
                                style = MaterialTheme.typography.titleSmall
                            )
                            similarPoems.take(8).forEach { sim ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigatePoem(sim.poemId) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = sim.fullTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (sim.excerpt.isNotBlank()) {
                                            Text(
                                                text = sim.excerpt,
                                                style = MaterialTheme.typography.bodySmall,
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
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
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        poem.comments.forEach { comment ->
                            CommentCard(comment = comment)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    selectedCoupletForMenu?.let { block ->
        val fullCoupletText = if (!block.secondText.isNullOrBlank()) {
            "${block.firstText}\n${block.secondText}"
        } else {
            block.firstText
        }
        AlertDialog(
            onDismissRequest = { selectedCoupletForMenu = null },
            title = { Text("عملیات روی بیت", style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    text = fullCoupletText,
                    fontFamily = poemFontFamily,
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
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
        shape = RoundedCornerShape(12.dp),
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
        modifier = Modifier.fillMaxWidth()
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
        title = { Text("یادداشت شخصی برای این شعر") },
        text = {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = { Text("برداشت یا یادداشت خود را بنویسید...") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("personal_note_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(noteText) },
                modifier = Modifier.testTag("save_note_button")
            ) {
                Text("ذخیره در علاقه‌مندی‌ها")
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
    cm.setPrimaryClip(ClipData.newPlainText("Ganjoor Verse", text))
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری شعر"))
}
