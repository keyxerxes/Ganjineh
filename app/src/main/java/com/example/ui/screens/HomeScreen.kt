package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.download.OfflineDownloadManager
import com.example.domain.model.DownloadStatus
import com.example.domain.model.Poet
import com.example.ui.components.ActiveDownloadsBanner
import com.example.ui.components.AppUpdateBanner
import com.example.ui.components.BundledArtworkBanner
import com.example.ui.components.DownloadStatusPill
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.GanjoorVersionFooter
import com.example.ui.components.PoetAvatar
import com.example.ui.components.toPersianDigits
import com.example.ui.viewmodel.HomeUiState
import com.example.update.AppUpdateInfo
import com.example.update.UpdateUiState
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    updateState: UpdateUiState,
    dismissedUpdateVersionCode: Int,
    onPoetClick: (Poet) -> Unit,
    onDownloadPoet: (Poet) -> Unit,
    onCancelDownload: (String) -> Unit,
    onFilterQueryChange: (String) -> Unit,
    onToggleOfflineOnly: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenFaal: () -> Unit,
    onOpenRandomPoem: () -> Unit,
    onOpenAppearanceSettings: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onStartUpdateDownload: (AppUpdateInfo) -> Unit,
    onCancelUpdateDownload: () -> Unit,
    onInstallUpdate: (File, AppUpdateInfo) -> Unit,
    onDismissUpdate: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "گنجینه",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (uiState.totalDownloadedPoems > 0) {
                            "${uiState.totalDownloadedPoems.toPersianDigits()} شعر آماده مطالعه آفلاین"
                        } else {
                            "گنجینه اشعار فارسی • آنلاین و آفلاین"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("home_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "جستجو در گنجور"
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("home_refresh_button")
                ) {
                    if (uiState.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "به‌روزرسانی فهرست شاعران"
                        )
                    }
                }
                IconButton(
                    onClick = onOpenUpdateDialog,
                    modifier = Modifier.testTag("home_update_button")
                ) {
                    val hasUpdate = updateState is UpdateUiState.UpdateAvailable ||
                        updateState is UpdateUiState.ReadyToInstall
                    BadgedBox(
                        badge = {
                            if (hasUpdate) {
                                Badge()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = "بررسی بروزرسانی",
                            tint = if (hasUpdate) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                IconButton(
                    onClick = onOpenAppearanceSettings,
                    modifier = Modifier.testTag("home_appearance_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = "تنظیمات تم و قلم"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        AppUpdateBanner(
            updateState = updateState,
            dismissedVersionCode = dismissedUpdateVersionCode,
            onDownload = onStartUpdateDownload,
            onCancelDownload = onCancelUpdateDownload,
            onInstall = onInstallUpdate,
            onDismiss = onDismissUpdate,
            onOpenDetails = onOpenUpdateDialog
        )

        ActiveDownloadsBanner(
            downloads = uiState.activeDownloads,
            onCancel = onCancelDownload
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columns = when {
                maxWidth >= 900.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Hero Ganjoor Banner + Fal & Random Quick Actions
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HeroFaalAndRandomSection(
                            onOpenFaal = onOpenFaal,
                            onOpenRandomPoem = onOpenRandomPoem
                        )

                        if (uiState.downloadedPoets.isNotEmpty()) {
                            DownloadedPoetsStrip(
                                poets = uiState.downloadedPoets,
                                onPoetClick = onPoetClick
                            )
                        }

                        // Filter & Quick Poet Search
                        OutlinedTextField(
                            value = uiState.filterQuery,
                            onValueChange = onFilterQueryChange,
                            placeholder = { Text("نام شاعر را پیدا کنید (مثلاً حافظ، سعدی، مولانا)...") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (uiState.filterQuery.isNotEmpty()) {
                                    IconButton(onClick = { onFilterQueryChange("") }) {
                                        Icon(imageVector = Icons.Filled.Clear, contentDescription = "پاک کردن")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("poet_filter_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = !uiState.showDownloadedOnly,
                                onClick = { onToggleOfflineOnly(false) },
                                label = { Text("همه شاعران") },
                                modifier = Modifier.testTag("filter_all_poets")
                            )
                            FilterChip(
                                selected = uiState.showDownloadedOnly,
                                onClick = { onToggleOfflineOnly(true) },
                                label = {
                                    Text("آفلاین (${uiState.downloadedPoets.size.toPersianDigits()})")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDone,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("filter_offline_poets")
                            )
                        }
                    }
                }

                if (uiState.isLoading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = "در حال دریافت فهرست شاعران از گنجور...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (uiState.errorMessage != null && uiState.poets.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ErrorRetryCard(
                            message = "اتصال به سرور گنجور برقرار نشد. اگر اینترنت ندارید، از آثار دانلودشده استفاده کنید.",
                            onRetry = onRefresh
                        )
                    }
                } else if (uiState.poets.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (uiState.showDownloadedOnly) {
                                        "هنوز اثری برای مطالعه آفلاین دانلود نکرده‌اید"
                                    } else {
                                        "شاعری با این عنوان یافت نشد"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (uiState.showDownloadedOnly) {
                                        "روی دکمه دانلود کنار هر شاعر یا کتاب بزنید تا همیشه بدون اینترنت در دسترس باشد."
                                    } else {
                                        "عبارت جستجو را تغییر دهید."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(uiState.poets, key = { it.id }) { poet ->
                        val isDownloading = uiState.activeDownloads[OfflineDownloadManager.poetKey(poet.id)]?.isFinished == false
                        PoetGridCard(
                            poet = poet,
                            isDownloading = isDownloading,
                            onClick = { onPoetClick(poet) },
                            onDownloadClick = { onDownloadPoet(poet) }
                        )
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    GanjoorVersionFooter(
                        versionName = BuildConfig.VERSION_NAME,
                        onClick = onOpenUpdateDialog
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroFaalAndRandomSection(
    onOpenFaal: () -> Unit,
    onOpenRandomPoem: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            onClick = onOpenFaal,
            modifier = Modifier
                .weight(1.35f)
                .height(104.dp)
                .testTag("home_faal_card"),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                BundledArtworkBanner(
                    drawableRes = R.drawable.img_faal_banner_1798647598089,
                    contentDescription = "فال حافظ",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "فال حافظ",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "نیت کنید و تفألی به دیوان خواجه بزنید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2
                    )
                }
            }
        }

        Card(
            onClick = onOpenRandomPoem,
            modifier = Modifier
                .weight(1f)
                .height(104.dp)
                .testTag("home_random_poem_card"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = Icons.Filled.Casino,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "شعر تصادفی",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "از گنجینه شاعران",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadedPoetsStrip(
    poets: List<Poet>,
    onPoetClick: (Poet) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "دسترسی سریع آفلاین",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.secondary
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(poets, key = { "offline_${it.id}" }) { poet ->
                AssistChip(
                    onClick = { onPoetClick(poet) },
                    label = {
                        Text("${poet.name} (${poet.downloadedPoemCount.toPersianDigits()})")
                    },
                    leadingIcon = {
                        PoetAvatar(
                            name = poet.name,
                            imageUrl = poet.imageUrl,
                            size = 24.dp
                        )
                    },
                    modifier = Modifier.testTag("offline_strip_poet_${poet.id}")
                )
            }
        }
    }
}

@Composable
private fun PoetGridCard(
    poet: Poet,
    isDownloading: Boolean,
    onClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("poet_card_${poet.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                PoetAvatar(
                    name = poet.name,
                    imageUrl = poet.imageUrl,
                    size = 64.dp,
                    modifier = Modifier.align(Alignment.Center)
                )
                IconButton(
                    onClick = onDownloadClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("download_poet_btn_${poet.id}")
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (poet.downloadStatus == DownloadStatus.COMPLETE) {
                                Icons.Filled.CloudDone
                            } else {
                                Icons.Filled.Download
                            },
                            contentDescription = "دانلود آثار ${poet.name}",
                            tint = if (poet.downloadStatus == DownloadStatus.COMPLETE) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = poet.name,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val subtitle = poet.nickname?.takeIf { it.isNotBlank() }
                ?: if (poet.birthYearLHijri != null || poet.deathYearLHijri != null) {
                    val b = poet.birthYearLHijri?.toPersianDigits() ?: "؟"
                    val d = poet.deathYearLHijri?.toPersianDigits() ?: "؟"
                    "$b تا $d ق"
                } else {
                    "شاعر پارسی‌سرا"
                }

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (poet.downloadedPoemCount > 0) {
                DownloadStatusPill(
                    status = poet.downloadStatus,
                    poemCount = poet.downloadedPoemCount
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = "آنلاین",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
