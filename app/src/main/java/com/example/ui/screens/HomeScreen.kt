package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.download.OfflineDownloadManager
import com.example.domain.model.DownloadStatus
import com.example.domain.model.Poet
import com.example.domain.model.PoetFilterTab
import com.example.ui.components.ActiveDownloadsBanner
import com.example.ui.components.AppUpdateBanner
import com.example.ui.components.BundledArtworkBanner
import com.example.ui.components.DownloadStatusPill
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.GanjoorVersionFooter
import com.example.ui.components.PackageSizeBadge
import com.example.ui.components.PoemUpdateBadge
import com.example.ui.components.PoetAvatar
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.viewmodel.HomeUiState
import com.example.update.AppUpdateInfo
import com.example.update.UpdateUiState
import java.io.File

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    updateState: UpdateUiState,
    dismissedUpdateVersionCode: Int,
    onPoetClick: (Poet) -> Unit,
    onDownloadPoet: (Poet, Boolean) -> Unit,
    onUpdateAllOutdated: () -> Unit,
    onCheckPoemUpdates: () -> Unit,
    onDismissPoemUpdateNotice: () -> Unit,
    onCancelDownload: (String) -> Unit,
    onFilterQueryChange: (String) -> Unit,
    onSelectTab: (PoetFilterTab) -> Unit,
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
    bottomContentPadding: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Editorial Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "گنجینه",
                    fontFamily = AmiriFontFamily,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (uiState.totalDownloadedPoems > 0) {
                        "${uiState.totalDownloadedPoems.toPersianDigits()} شعر آماده بدون اینترنت"
                    } else {
                        "کتابخانه مدرن شعر و ادب پارسی"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HeaderActionCircle(
                    onClick = onOpenSearch,
                    testTag = "home_search_button"
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "جستجو در اشعار",
                        modifier = Modifier.size(20.dp)
                    )
                }
                HeaderActionCircle(
                    onClick = onRefresh,
                    testTag = "home_refresh_button"
                ) {
                    if (uiState.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "به‌روزرسانی فهرست",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                val hasAppUpdate = updateState is UpdateUiState.UpdateAvailable ||
                    updateState is UpdateUiState.ReadyToInstall
                HeaderActionCircle(
                    onClick = onOpenUpdateDialog,
                    testTag = "home_update_button",
                    highlighted = hasAppUpdate
                ) {
                    BadgedBox(badge = { if (hasAppUpdate) Badge() }) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = "بروزرسانی برنامه",
                            tint = if (hasAppUpdate) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                HeaderActionCircle(
                    onClick = onOpenAppearanceSettings,
                    testTag = "home_appearance_button"
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = "تنظیمات تم و قلم",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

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

        AnimatedVisibility(visible = uiState.poemUpdateNotice != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = uiState.poemUpdateNotice.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissPoemUpdateNotice) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "بستن",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columns = when {
                maxWidth >= 900.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = bottomContentPadding
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Hero Editorial Banner
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        HeroEditorialBanner(
                            allPoetsCount = uiState.allPoetsCount,
                            offlinePoetsCount = uiState.downloadedPoets.size,
                            onOpenFaal = onOpenFaal,
                            onOpenRandomPoem = onOpenRandomPoem
                        )

                        // Outdated Poems Alert Banner
                        if (uiState.outdatedPoets.isNotEmpty()) {
                            PoemUpdatesAvailableBanner(
                                count = uiState.outdatedPoets.size,
                                onUpdateAll = onUpdateAllOutdated,
                                onShowUpdatesTab = { onSelectTab(PoetFilterTab.UPDATES) }
                            )
                        }

                        // Offline Poets Quick Shelf
                        if (uiState.downloadedPoets.isNotEmpty()) {
                            DownloadedPoetsShelf(
                                poets = uiState.downloadedPoets,
                                onPoetClick = onPoetClick,
                                onCheckUpdates = onCheckPoemUpdates,
                                isCheckingUpdates = uiState.isCheckingPoemUpdates
                            )
                        }

                        // Modern Pill Search Field
                        OutlinedTextField(
                            value = uiState.filterQuery,
                            onValueChange = onFilterQueryChange,
                            placeholder = { Text("جستجوی نام شاعر (حافظ، سعدی، مولانا...)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                if (uiState.filterQuery.isNotEmpty()) {
                                    IconButton(onClick = { onFilterQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Filled.Clear,
                                            contentDescription = "پاک کردن"
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("poet_filter_input")
                        )

                        // Modern Filter Tab Pills
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(PoetFilterTab.entries) { tab ->
                                val countLabel = when (tab) {
                                    PoetFilterTab.OFFLINE -> uiState.downloadedPoets.size
                                    PoetFilterTab.UPDATES -> uiState.outdatedPoets.size
                                    else -> null
                                }
                                if (tab == PoetFilterTab.UPDATES && uiState.outdatedPoets.isEmpty() && uiState.selectedTab != tab) {
                                    return@items
                                }
                                val selected = uiState.selectedTab == tab
                                Surface(
                                    onClick = { onSelectTab(tab) },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier.testTag("filter_tab_${tab.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (tab == PoetFilterTab.COMPACT) {
                                            Icon(
                                                imageVector = Icons.Filled.Bolt,
                                                contentDescription = null,
                                                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        } else if (tab == PoetFilterTab.UPDATES) {
                                            Icon(
                                                imageVector = Icons.Filled.Update,
                                                contentDescription = null,
                                                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        Text(
                                            text = if (countLabel != null && countLabel > 0) {
                                                "${tab.labelFa} (${countLabel.toPersianDigits()})"
                                            } else {
                                                tab.labelFa
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.isLoading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = "در حال دریافت فهرست بسته‌های سبک گنجور...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (uiState.errorMessage != null && uiState.poets.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ErrorRetryCard(
                            message = "اتصال به سرور گنجور برقرار نشد. از دیوان‌های دانلودشده خود استفاده کنید یا دوباره تلاش کنید.",
                            onRetry = onRefresh
                        )
                    }
                } else if (uiState.poets.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = when (uiState.selectedTab) {
                                        PoetFilterTab.OFFLINE -> "هنوز دیوانی برای مطالعه آفلاین دانلود نکرده‌اید"
                                        PoetFilterTab.UPDATES -> "همه دیوان‌های دانلودشده شما به‌روز هستند"
                                        else -> "شاعری با این عنوان پیدا نشد"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (uiState.selectedTab == PoetFilterTab.OFFLINE) {
                                        "بسته‌های فشرده هر شاعر معمولاً کمتر از ۱ مگابایت هستند و در چند ثانیه ذخیره می‌شوند."
                                    } else {
                                        "عبارت جستجو یا دسته‌بندی را تغییر دهید."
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
                        ModernPoetCard(
                            poet = poet,
                            isDownloading = isDownloading,
                            onClick = { onPoetClick(poet) },
                            onDownloadClick = { onDownloadPoet(poet, poet.hasPoemUpdate) }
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
private fun HeaderActionCircle(
    onClick: () -> Unit,
    testTag: String,
    highlighted: Boolean = false,
    content: @Composable () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (highlighted) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.size(48.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxSize()
                .testTag(testTag)
        ) {
            content()
        }
    }
}

@Composable
private fun HeroEditorialBanner(
    allPoetsCount: Int,
    offlinePoetsCount: Int,
    onOpenFaal: () -> Unit,
    onOpenRandomPoem: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            BundledArtworkBanner(
                drawableRes = R.drawable.img_ganjineh_hero_1798695335618,
                contentDescription = "گنجینه شعر پارسی",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x6606191B),
                                Color(0xB806191B),
                                Color(0xEE06191B)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0x33FFFFFF)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = Color(0xFFE9C97E),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "دانلود فوق‌سریع زیر ۱ مگابایت",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFF8E8)
                            )
                        }
                    }
                    if (allPoetsCount > 0) {
                        Text(
                            text = "${allPoetsCount.toPersianDigits()} شاعر",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE9C97E),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "جهان شعر پارسی، همیشه در جیب شما",
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFFAF0)
                    )
                    Text(
                        text = if (offlinePoetsCount > 0) {
                            "${offlinePoetsCount.toPersianDigits()} دیوان کامل روی گوشی ذخیره و آماده مطالعه آفلاین است."
                        } else {
                            "هر دیوان را یکجا، سبک و مطابق آخرین نسخه گنجور دریافت کنید."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE0ECEC)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenFaal,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD9AE5F),
                            contentColor = Color(0xFF1F1604)
                        ),
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("home_faal_card")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("فال حافظ", fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        onClick = onOpenRandomPoem,
                        shape = RoundedCornerShape(50),
                        color = Color(0x33FFFFFF),
                        border = BorderStroke(1.dp, Color(0x66FFFFFF)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_random_poem_card")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Casino,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "شعر تصادفی",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PoemUpdatesAvailableBanner(
    count: Int,
    onUpdateAll: () -> Unit,
    onShowUpdatesTab: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onShowUpdatesTab)
            .testTag("poem_updates_banner"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Update,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${count.toPersianDigits()} دیوان ویرایش تازه دارد",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "اشعار در گنجور بروز شده‌اند؛ دوباره دریافت کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                )
            }
            Button(
                onClick = onUpdateAll,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.testTag("update_all_poems_button")
            ) {
                Text("آپدیت همه", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DownloadedPoetsShelf(
    poets: List<Poet>,
    onPoetClick: (Poet) -> Unit,
    onCheckUpdates: () -> Unit,
    isCheckingUpdates: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "دیوان‌های آماده من",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Surface(
                onClick = onCheckUpdates,
                enabled = !isCheckingUpdates,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.testTag("home_check_poem_updates")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isCheckingUpdates) {
                        CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Update,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = if (isCheckingUpdates) "در حال بررسی..." else "بررسی آپدیت اشعار",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(poets, key = { "offline_${it.id}" }) { poet ->
                Column(
                    modifier = Modifier
                        .width(74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onPoetClick(poet) }
                        .padding(vertical = 4.dp)
                        .testTag("offline_strip_poet_${poet.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box {
                        PoetAvatar(
                            name = poet.name,
                            imageUrl = poet.preferredAvatarModel,
                            size = 58.dp,
                            highlightRing = true
                        )
                        if (poet.hasPoemUpdate) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary)
                            )
                        }
                    }
                    Text(
                        text = poet.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ModernPoetCard(
    poet: Poet,
    isDownloading: Boolean,
    onClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    val isOfflineComplete = poet.downloadStatus == DownloadStatus.COMPLETE
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("poet_card_${poet.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(
            width = if (poet.hasPoemUpdate) 1.5.dp else 1.dp,
            color = if (poet.hasPoemUpdate) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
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
                    imageUrl = poet.preferredAvatarModel,
                    size = 72.dp,
                    highlightRing = isOfflineComplete,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .align(Alignment.Center)
                )

                Surface(
                    shape = CircleShape,
                    color = when {
                        poet.hasPoemUpdate -> MaterialTheme.colorScheme.secondaryContainer
                        isOfflineComplete -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.TopEnd)
                ) {
                    IconButton(
                        onClick = onDownloadClick,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("download_poet_btn_${poet.id}")
                    ) {
                        if (isDownloading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = when {
                                    poet.hasPoemUpdate -> Icons.Filled.Update
                                    isOfflineComplete -> Icons.Filled.CloudDone
                                    else -> Icons.Filled.Download
                                },
                                contentDescription = if (poet.hasPoemUpdate) {
                                    "بروزرسانی اشعار ${poet.name}"
                                } else {
                                    "دانلود آثار ${poet.name}"
                                },
                                tint = when {
                                    poet.hasPoemUpdate -> MaterialTheme.colorScheme.secondary
                                    isOfflineComplete -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = poet.name,
                fontFamily = AmiriFontFamily,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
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

            Spacer(modifier = Modifier.height(10.dp))

            when {
                poet.hasPoemUpdate -> PoemUpdateBadge()
                poet.downloadedPoemCount > 0 -> DownloadStatusPill(
                    status = poet.downloadStatus,
                    poemCount = poet.downloadedPoemCount
                )
                poet.gdbSizeBytes > 0L -> PackageSizeBadge(sizeBytes = poet.gdbSizeBytes)
                else -> Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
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
