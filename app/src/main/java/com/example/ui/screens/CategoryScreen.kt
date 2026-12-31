package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.download.OfflineDownloadManager
import com.example.domain.model.CategoryPage
import com.example.domain.model.CategorySummary
import com.example.domain.model.DownloadStatus
import com.example.domain.model.PoemSummary
import com.example.domain.model.Poet
import com.example.ui.components.ActiveDownloadsBanner
import com.example.ui.components.DownloadStatusPill
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeaderCircleButton
import com.example.ui.components.GlassSearchBar
import com.example.ui.components.GlassStickyTopBar
import com.example.ui.components.LocalRootHazeState
import com.example.ui.components.OrnamentalDivider
import com.example.ui.components.PackageSizeBadge
import com.example.ui.components.PoemUpdateBadge
import com.example.ui.components.PoetAvatar
import com.example.ui.components.formatCompactSize
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.viewmodel.CategoryContentState
import com.example.ui.viewmodel.CategoryScreenState
import dev.chrisbanes.haze.hazeSource

@Composable
fun CategoryScreen(
    uiState: CategoryScreenState,
    onBack: () -> Unit,
    onHomeClick: () -> Unit,
    onBreadcrumbClick: (Int) -> Unit,
    onSubCategoryClick: (CategorySummary, Int?) -> Unit,
    onPoemClick: (PoemSummary) -> Unit,
    onDownloadPoet: (Poet, Boolean) -> Unit,
    onDownloadCategory: (poetId: Int, poetName: String, catId: Int, catTitle: String) -> Unit,
    onDeleteCategoryOffline: (catId: Int, poetId: Int) -> Unit,
    onCancelDownload: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pageTitle = (uiState.content as? CategoryContentState.Success)?.page?.title ?: "در حال بارگذاری..."
    val hazeState = LocalRootHazeState.current
    val tokens = LocalGlassTokens.current
    var topOverlayHeightPx by remember { mutableIntStateOf(0) }
    val topOverlayDp = with(LocalDensity.current) { topOverlayHeightPx.toDp() }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = modifier.fillMaxSize()) {
        // Content Source Layer (zIndex = 1f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .let { if (hazeState != null) it.hazeSource(state = hazeState, zIndex = 1f) else it },
            contentAlignment = Alignment.TopCenter
        ) {
            when (val content = uiState.content) {
                is CategoryContentState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        GlassCard(shape = RoundedCornerShape(24.dp), tintColor = tokens.cardTint) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator()
                                Text("در حال بارگذاری دیوان...")
                            }
                        }
                    }
                }
                is CategoryContentState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ErrorRetryCard(message = content.message, onRetry = onRetry)
                    }
                }
                is CategoryContentState.Success -> {
                    val page = content.page
                    CategoryPageBody(
                        page = page,
                        filterText = uiState.filterText,
                        isDownloadingPoet = page.poet?.let {
                            uiState.activeDownloads[OfflineDownloadManager.poetKey(it.id)]?.isFinished == false
                        } ?: false,
                        isDownloadingCat = uiState.activeDownloads[OfflineDownloadManager.catKey(page.categoryId)]?.isFinished == false,
                        topContentPadding = topOverlayDp + 10.dp,
                        bottomContentPadding = navBarBottom + 24.dp,
                        onHomeClick = onHomeClick,
                        onBreadcrumbClick = onBreadcrumbClick,
                        onSubCategoryClick = { sub -> onSubCategoryClick(sub, page.poet?.id) },
                        onPoemClick = onPoemClick,
                        onDownloadPoet = onDownloadPoet,
                        onDownloadCategory = onDownloadCategory,
                        onDeleteCategoryOffline = onDeleteCategoryOffline,
                        onFilterChange = onFilterChange,
                        modifier = Modifier.widthIn(max = 820.dp)
                    )
                }
            }
        }

        // Sticky Frosted Header
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .onSizeChanged { topOverlayHeightPx = it.height }
        ) {
            GlassStickyTopBar(
                navigationIcon = {
                    GlassHeaderCircleButton(
                        onClick = onBack,
                        testTag = "category_back_button"
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = pageTitle,
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )

            ActiveDownloadsBanner(
                downloads = uiState.activeDownloads,
                onCancel = onCancelDownload
            )
        }
    }
}

@Composable
private fun CategoryPageBody(
    page: CategoryPage,
    filterText: String,
    isDownloadingPoet: Boolean,
    isDownloadingCat: Boolean,
    topContentPadding: Dp,
    bottomContentPadding: Dp,
    onHomeClick: () -> Unit,
    onBreadcrumbClick: (Int) -> Unit,
    onSubCategoryClick: (CategorySummary) -> Unit,
    onPoemClick: (PoemSummary) -> Unit,
    onDownloadPoet: (Poet, Boolean) -> Unit,
    onDownloadCategory: (poetId: Int, poetName: String, catId: Int, catTitle: String) -> Unit,
    onDeleteCategoryOffline: (catId: Int, poetId: Int) -> Unit,
    onFilterChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var bioExpanded by remember { mutableStateOf(false) }
    val tokens = LocalGlassTokens.current
    val filteredSubs = remember(page.subCategories, filterText) {
        if (filterText.isBlank()) page.subCategories
        else page.subCategories.filter { it.title.contains(filterText.trim()) }
    }
    val filteredPoems = remember(page.poems, filterText) {
        if (filterText.isBlank()) page.poems
        else page.poems.filter {
            it.title.contains(filterText.trim()) || (it.excerpt?.contains(filterText.trim()) == true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topContentPadding,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Frosted Pill Breadcrumbs
        item {
            LazyRow(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    GlassCard(
                        onClick = onHomeClick,
                        shape = RoundedCornerShape(50),
                        tintColor = tokens.elevatedCardTint,
                        blurRadius = 18.dp,
                        modifier = Modifier.testTag("breadcrumb_home")
                    ) {
                        Text(
                            text = "گنجینه",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
                itemsIndexed(page.breadcrumbs) { index, crumb ->
                    val isLast = index == page.breadcrumbs.lastIndex
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GlassCard(
                            onClick = if (!isLast) ({ onBreadcrumbClick(crumb.id) }) else null,
                            shape = RoundedCornerShape(50),
                            tintColor = if (isLast) tokens.accentTint else tokens.cardTint,
                            blurRadius = 18.dp
                        ) {
                            Text(
                                text = crumb.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isLast) FontWeight.Bold else FontWeight.Normal,
                                color = if (isLast) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Frosted Hero Poet Card
        page.poet?.let { poet ->
            item {
                val sizeLabel = formatCompactSize(poet.gdbSizeBytes)
                GlassCard(
                    shape = RoundedCornerShape(26.dp),
                    tintColor = tokens.elevatedCardTint,
                    blurRadius = 26.dp,
                    borderBrush = if (poet.hasPoemUpdate) {
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f),
                                tokens.borderBottom
                            )
                        )
                    } else null
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            PoetAvatar(
                                name = poet.name,
                                imageUrl = poet.preferredAvatarModel,
                                size = 72.dp,
                                highlightRing = poet.downloadStatus == DownloadStatus.COMPLETE
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = poet.name,
                                    fontFamily = AmiriFontFamily,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!poet.nickname.isNullOrBlank()) {
                                    Text(
                                        text = poet.nickname,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (poet.downloadedPoemCount > 0) {
                                        DownloadStatusPill(
                                            status = poet.downloadStatus,
                                            poemCount = poet.downloadedPoemCount
                                        )
                                    }
                                    if (poet.hasPoemUpdate) {
                                        PoemUpdateBadge()
                                    } else if (poet.gdbSizeBytes > 0L) {
                                        PackageSizeBadge(sizeBytes = poet.gdbSizeBytes)
                                    }
                                }
                            }
                        }

                        if (!poet.installedPubDate.isNullOrBlank() || !poet.remotePubDate.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = tokens.cardTint
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (!poet.installedPubDate.isNullOrBlank()) {
                                            "نسخه ذخیره‌شده: ${poet.installedPubDate.toPersianDigits()}"
                                        } else {
                                            "آخرین نسخه گنجور:"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (!poet.remotePubDate.isNullOrBlank()) {
                                        Text(
                                            text = poet.remotePubDate.toPersianDigits(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (poet.hasPoemUpdate) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        if (!poet.description.isNullOrBlank()) {
                            Text(
                                text = poet.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = if (bioExpanded) 30 else 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { bioExpanded = !bioExpanded }
                            )
                        }

                        OrnamentalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onDownloadPoet(
                                        poet,
                                        poet.hasPoemUpdate || poet.downloadStatus == DownloadStatus.COMPLETE
                                    )
                                },
                                enabled = !isDownloadingPoet,
                                shape = RoundedCornerShape(50),
                                colors = if (poet.hasPoemUpdate) {
                                    ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    )
                                } else {
                                    ButtonDefaults.buttonColors()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("download_full_poet_button")
                            ) {
                                Icon(
                                    imageVector = when {
                                        poet.hasPoemUpdate -> Icons.Filled.Update
                                        poet.downloadStatus == DownloadStatus.COMPLETE -> Icons.Filled.Refresh
                                        poet.hasFastPackage -> Icons.Filled.Bolt
                                        else -> Icons.Filled.Download
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isDownloadingPoet -> "در حال دریافت..."
                                        poet.hasPoemUpdate -> "بروزرسانی اشعار" + if (sizeLabel.isNotBlank()) " ($sizeLabel)" else ""
                                        poet.downloadStatus == DownloadStatus.COMPLETE -> "دریافت مجدد دیوان"
                                        sizeLabel.isNotBlank() -> "دانلود کل دیوان ($sizeLabel)"
                                        else -> "دانلود کل آثار"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (page.categoryId != poet.rootCatId) {
                                OutlinedButton(
                                    onClick = {
                                        onDownloadCategory(poet.id, poet.name, page.categoryId, page.title)
                                    },
                                    enabled = !isDownloadingCat,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("download_current_category_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (page.isDownloaded) "دوباره" else "این بخش")
                                }
                            }
                        }

                        if (page.isDownloaded && page.categoryId != poet.rootCatId) {
                            TextButton(
                                onClick = { onDeleteCategoryOffline(page.categoryId, poet.id) },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("حذف نسخه آفلاین این بخش")
                            }
                        }
                    }
                }
            }
        }

        if (page.subCategories.size + page.poems.size > 6) {
            item {
                GlassSearchBar(
                    query = filterText,
                    onQueryChange = onFilterChange,
                    placeholder = "جستجو در عنوان یا مطلع این بخش...",
                    testTag = "category_filter_input"
                )
            }
        }

        // Sub-categories (Books)
        if (filteredSubs.isNotEmpty()) {
            item {
                Text(
                    text = "بخش‌ها و کتاب‌ها (${filteredSubs.size.toPersianDigits()})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(filteredSubs, key = { "cat_${it.id}" }) { sub ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subcategory_card_${sub.id}"),
                    shape = RoundedCornerShape(20.dp),
                    tintColor = tokens.cardTint,
                    onClick = { onSubCategoryClick(sub) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!sub.description.isNullOrBlank()) {
                                Text(
                                    text = sub.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (sub.isDownloaded) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = "آفلاین آماده",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                val pId = page.poet?.id ?: 0
                                val pName = page.poet?.name.orEmpty()
                                onDownloadCategory(pId, pName, sub.id, sub.title)
                            },
                            modifier = Modifier.testTag("download_subcategory_${sub.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = "دانلود ${sub.title}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Poems list
        if (filteredPoems.isNotEmpty()) {
            item {
                Text(
                    text = "اشعار (${filteredPoems.size.toPersianDigits()})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            itemsIndexed(filteredPoems, key = { _, p -> "poem_${p.id}" }) { index, poem ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("poem_row_${poem.id}"),
                    shape = RoundedCornerShape(18.dp),
                    tintColor = tokens.cardTint,
                    onClick = { onPoemClick(poem) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (index + 1).toPersianDigits(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = poem.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!poem.excerpt.isNullOrBlank()) {
                                Text(
                                    text = poem.excerpt,
                                    fontFamily = AmiriFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (poem.isDownloaded) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = "ذخیره‌شده برای مطالعه آفلاین",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
