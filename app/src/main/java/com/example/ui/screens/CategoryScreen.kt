package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.components.PoetAvatar
import com.example.ui.components.toPersianDigits
import com.example.ui.viewmodel.CategoryContentState
import com.example.ui.viewmodel.CategoryScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    uiState: CategoryScreenState,
    onBack: () -> Unit,
    onHomeClick: () -> Unit,
    onBreadcrumbClick: (Int) -> Unit,
    onSubCategoryClick: (CategorySummary, Int?) -> Unit,
    onPoemClick: (PoemSummary) -> Unit,
    onDownloadPoet: (Poet) -> Unit,
    onDownloadCategory: (poetId: Int, poetName: String, catId: Int, catTitle: String) -> Unit,
    onDeleteCategoryOffline: (catId: Int, poetId: Int) -> Unit,
    onCancelDownload: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pageTitle = (uiState.content as? CategoryContentState.Success)?.page?.title ?: "در حال بارگذاری..."

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = pageTitle,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("category_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        ActiveDownloadsBanner(
            downloads = uiState.activeDownloads,
            onCancel = onCancelDownload
        )

        when (val content = uiState.content) {
            is CategoryContentState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("در حال دریافت فهرست از گنجور...")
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
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    CategoryPageBody(
                        page = page,
                        filterText = uiState.filterText,
                        isDownloadingPoet = page.poet?.let {
                            uiState.activeDownloads[OfflineDownloadManager.poetKey(it.id)]?.isFinished == false
                        } ?: false,
                        isDownloadingCat = uiState.activeDownloads[OfflineDownloadManager.catKey(page.categoryId)]?.isFinished == false,
                        onHomeClick = onHomeClick,
                        onBreadcrumbClick = onBreadcrumbClick,
                        onSubCategoryClick = { sub -> onSubCategoryClick(sub, page.poet?.id) },
                        onPoemClick = onPoemClick,
                        onDownloadPoet = onDownloadPoet,
                        onDownloadCategory = onDownloadCategory,
                        onDeleteCategoryOffline = onDeleteCategoryOffline,
                        onFilterChange = onFilterChange,
                        modifier = Modifier.widthIn(max = 800.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryPageBody(
    page: CategoryPage,
    filterText: String,
    isDownloadingPoet: Boolean,
    isDownloadingCat: Boolean,
    onHomeClick: () -> Unit,
    onBreadcrumbClick: (Int) -> Unit,
    onSubCategoryClick: (CategorySummary) -> Unit,
    onPoemClick: (PoemSummary) -> Unit,
    onDownloadPoet: (Poet) -> Unit,
    onDownloadCategory: (poetId: Int, poetName: String, catId: Int, catTitle: String) -> Unit,
    onDeleteCategoryOffline: (catId: Int, poetId: Int) -> Unit,
    onFilterChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var bioExpanded by remember { mutableStateOf(false) }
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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Ganjoor Breadcrumb trail
        item {
            LazyRow(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    TextButton(
                        onClick = onHomeClick,
                        modifier = Modifier.testTag("breadcrumb_home")
                    ) {
                        Text("گنجور", style = MaterialTheme.typography.labelLarge)
                    }
                }
                itemsIndexed(page.breadcrumbs) { index, crumb ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val isLast = index == page.breadcrumbs.lastIndex
                        TextButton(
                            onClick = { if (!isLast) onBreadcrumbClick(crumb.id) },
                            enabled = !isLast
                        ) {
                            Text(
                                text = crumb.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isLast) FontWeight.Bold else FontWeight.Normal,
                                color = if (isLast) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Poet header & Full Poet Download button
        page.poet?.let { poet ->
            item {
                Card(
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
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PoetAvatar(
                                name = poet.name,
                                imageUrl = poet.imageUrl,
                                size = 58.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = poet.name,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                if (!poet.nickname.isNullOrBlank()) {
                                    Text(
                                        text = poet.nickname,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                DownloadStatusPill(
                                    status = poet.downloadStatus,
                                    poemCount = poet.downloadedPoemCount
                                )
                            }
                        }

                        if (!poet.description.isNullOrBlank()) {
                            Text(
                                text = poet.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = if (bioExpanded) 20 else 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { bioExpanded = !bioExpanded }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onDownloadPoet(poet) },
                                enabled = !isDownloadingPoet,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("download_full_poet_button")
                            ) {
                                Icon(
                                    imageVector = if (poet.downloadStatus == DownloadStatus.COMPLETE) {
                                        Icons.Filled.CloudDone
                                    } else {
                                        Icons.Filled.Download
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isDownloadingPoet -> "در حال دانلود..."
                                        poet.downloadStatus == DownloadStatus.COMPLETE -> "به‌روزرسانی کل آثار"
                                        else -> "دانلود کل آثار شاعر"
                                    }
                                )
                            }

                            if (page.categoryId != poet.rootCatId) {
                                OutlinedButton(
                                    onClick = {
                                        onDownloadCategory(poet.id, poet.name, page.categoryId, page.title)
                                    },
                                    enabled = !isDownloadingCat,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("download_current_category_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (page.isDownloaded) "دانلود مجدد بخش" else "دانلود این کتاب")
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

        // Filter box inside large books/collections
        if (page.subCategories.size + page.poems.size > 6) {
            item {
                OutlinedTextField(
                    value = filterText,
                    onValueChange = onFilterChange,
                    placeholder = { Text("جستجو در عنوان یا مطلع این بخش...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_filter_input")
                )
            }
        }

        // Sub-categories (Books / Sections)
        if (filteredSubs.isNotEmpty()) {
            item {
                Text(
                    text = "بخش‌ها و کتاب‌ها (${filteredSubs.size.toPersianDigits()})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(filteredSubs, key = { "cat_${it.id}" }) { sub ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSubCategoryClick(sub) }
                        .testTag("subcategory_card_${sub.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.titleSmall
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
                                tint = MaterialTheme.colorScheme.secondary,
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
                    color = MaterialTheme.colorScheme.primary
                )
            }
            itemsIndexed(filteredPoems, key = { _, p -> "poem_${p.id}" }) { index, poem ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPoemClick(poem) }
                        .testTag("poem_row_${poem.id}"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = (index + 1).toPersianDigits(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = poem.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!poem.excerpt.isNullOrBlank()) {
                                Text(
                                    text = poem.excerpt,
                                    style = MaterialTheme.typography.bodySmall,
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
                                tint = MaterialTheme.colorScheme.secondary,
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
    }
}
