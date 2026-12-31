package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoriteEntity
import com.example.domain.model.Poet
import com.example.ui.components.ActiveDownloadsBanner
import com.example.ui.components.DownloadStatusPill
import com.example.ui.components.PackageSizeBadge
import com.example.ui.components.PoemUpdateBadge
import com.example.ui.components.PoetAvatar
import com.example.ui.components.formatCompactSize
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.viewmodel.LibraryUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    uiState: LibraryUiState,
    onOpenPoem: (Int) -> Unit,
    onOpenPoet: (Poet) -> Unit,
    onRemoveFavorite: (Int) -> Unit,
    onUpdatePoetDownload: (Poet) -> Unit,
    onUpdateAllOutdated: () -> Unit,
    onCheckPoemUpdates: () -> Unit,
    onDismissUpdateMessage: () -> Unit,
    onDeletePoetDownload: (Int) -> Unit,
    onCancelDownload: (String) -> Unit,
    bottomContentPadding: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = "کتابخانه من",
                    fontFamily = AmiriFontFamily,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        ActiveDownloadsBanner(
            downloads = uiState.activeDownloads,
            onCancel = onCancelDownload
        )

        AnimatedVisibility(visible = uiState.updateCheckMessage != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.updateCheckMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissUpdateMessage) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "بستن",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Sleek Segmented Pill Tab Switcher
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SegmentedLibraryTab(
                        label = "علاقه‌مندی‌ها (${uiState.favorites.size.toPersianDigits()})",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        testTag = "tab_favorites",
                        modifier = Modifier.weight(1f)
                    )
                    SegmentedLibraryTab(
                        label = "آفلاین (${uiState.downloadedPoets.size.toPersianDigits()} دیوان)",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        testTag = "tab_downloads",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (selectedTab == 0) {
                FavoritesTabContent(
                    favorites = uiState.favorites,
                    onOpenPoem = onOpenPoem,
                    onRemoveFavorite = onRemoveFavorite,
                    bottomContentPadding = bottomContentPadding,
                    modifier = Modifier.widthIn(max = 800.dp)
                )
            } else {
                DownloadsTabContent(
                    poets = uiState.downloadedPoets,
                    outdatedCount = uiState.outdatedPoets.size,
                    totalDownloadedPoems = uiState.totalDownloadedPoems,
                    totalPackageSizeBytes = uiState.totalPackageSizeBytes,
                    isCheckingUpdates = uiState.isCheckingUpdates,
                    onOpenPoet = onOpenPoet,
                    onUpdatePoet = onUpdatePoetDownload,
                    onUpdateAllOutdated = onUpdateAllOutdated,
                    onCheckPoemUpdates = onCheckPoemUpdates,
                    onDeletePoet = onDeletePoetDownload,
                    bottomContentPadding = bottomContentPadding,
                    modifier = Modifier.widthIn(max = 800.dp)
                )
            }
        }
    }
}

@Composable
private fun SegmentedLibraryTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .height(44.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FavoritesTabContent(
    favorites: List<FavoriteEntity>,
    onOpenPoem: (Int) -> Unit,
    onRemoveFavorite: (Int) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    if (favorites.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Text(
                    text = "هنوز شعری نشانک‌گذاری نشده است",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "در صفحه هر شعر می‌توانید آن را ذخیره کنید و یادداشت شخصی بنویسید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(favorites, key = { it.poemId }) { fav ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenPoem(fav.poemId) }
                    .testTag("favorite_card_${fav.poemId}"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "${fav.poetName} • ${fav.poemTitle}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = fav.firstCouplet,
                            fontFamily = AmiriFontFamily,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (fav.personalNote.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "یادداشت: ${fav.personalNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { onRemoveFavorite(fav.poemId) },
                        modifier = Modifier.testTag("remove_favorite_${fav.poemId}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "حذف از علاقه‌مندی‌ها",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadsTabContent(
    poets: List<Poet>,
    outdatedCount: Int,
    totalDownloadedPoems: Int,
    totalPackageSizeBytes: Long,
    isCheckingUpdates: Boolean,
    onOpenPoet: (Poet) -> Unit,
    onUpdatePoet: (Poet) -> Unit,
    onUpdateAllOutdated: () -> Unit,
    onCheckPoemUpdates: () -> Unit,
    onDeletePoet: (Int) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    if (poets.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Text(
                    text = "محتوای آفلاین خالی است",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "از تب شاعران، بسته‌های سبک و سریع را دریافت کنید تا همیشه بدون اینترنت در دسترس باشند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Storage & Poem Updates Hero Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${totalDownloadedPoems.toPersianDigits()} شعر آفلاین",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            val sizeText = formatCompactSize(totalPackageSizeBytes)
                            Text(
                                text = if (sizeText.isNotBlank()) {
                                    "حجم کل بسته‌ها: $sizeText"
                                } else {
                                    "${poets.size.toPersianDigits()} دیوان ذخیره‌شده"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        if (outdatedCount > 0) {
                            PoemUpdateBadge(label = "${outdatedCount.toPersianDigits()} آپدیت")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCheckPoemUpdates,
                            enabled = !isCheckingUpdates,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("library_check_poem_updates")
                        ) {
                            if (isCheckingUpdates) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Update,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isCheckingUpdates) "بررسی..." else "بررسی آپدیت اشعار")
                        }

                        if (outdatedCount > 0) {
                            Button(
                                onClick = onUpdateAllOutdated,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("library_update_all_outdated")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("بروزرسانی همه")
                            }
                        }
                    }
                }
            }
        }

        items(poets, key = { it.id }) { poet ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenPoet(poet) }
                    .testTag("downloaded_poet_card_${poet.id}"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (poet.hasPoemUpdate) MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PoetAvatar(
                        name = poet.name,
                        imageUrl = poet.preferredAvatarModel,
                        size = 54.dp,
                        highlightRing = true
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = poet.name,
                            fontFamily = AmiriFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DownloadStatusPill(
                                status = poet.downloadStatus,
                                poemCount = poet.downloadedPoemCount
                            )
                            if (poet.hasPoemUpdate) {
                                PoemUpdateBadge()
                            } else if (poet.gdbSizeBytes > 0L) {
                                PackageSizeBadge(sizeBytes = poet.gdbSizeBytes)
                            }
                        }
                    }
                    IconButton(
                        onClick = { onUpdatePoet(poet) },
                        modifier = Modifier.testTag("update_poet_download_${poet.id}")
                    ) {
                        Icon(
                            imageVector = if (poet.hasPoemUpdate) Icons.Filled.Update else Icons.Filled.Refresh,
                            contentDescription = "بروزرسانی اشعار ${poet.name}",
                            tint = if (poet.hasPoemUpdate) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { onDeletePoet(poet.id) },
                        modifier = Modifier.testTag("delete_poet_download_${poet.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "حذف اشعار آفلاین ${poet.name}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
