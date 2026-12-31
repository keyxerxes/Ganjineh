package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.Poet
import com.example.domain.model.SearchMode
import com.example.domain.model.SearchResultItem
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSearchBar
import com.example.ui.components.GlassStickyTopBar
import com.example.ui.components.LocalRootHazeState
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.viewmodel.SearchUiState
import dev.chrisbanes.haze.hazeSource

@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onLoadMore: () -> Unit,
    onSelectPoet: (Poet?) -> Unit,
    onSelectMode: (SearchMode) -> Unit,
    onResultClick: (SearchResultItem) -> Unit,
    bottomContentPadding: Dp = 116.dp,
    modifier: Modifier = Modifier
) {
    val hazeState = LocalRootHazeState.current
    val tokens = LocalGlassTokens.current
    var topOverlayHeightPx by remember { mutableIntStateOf(0) }
    val topOverlayDp = with(LocalDensity.current) { topOverlayHeightPx.toDp() }

    Box(modifier = modifier.fillMaxSize()) {
        // Content Source Layer (zIndex = 1f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .let { if (hazeState != null) it.hazeSource(state = hazeState, zIndex = 1f) else it },
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 800.dp)
                    .fillMaxSize()
            ) {
                when {
                    uiState.isSearching && uiState.results.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = topOverlayDp),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassCard(shape = RoundedCornerShape(24.dp), tintColor = tokens.cardTint) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text("در حال جستجو در دیوان‌ها...")
                                }
                            }
                        }
                    }
                    uiState.errorMessage != null && uiState.results.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = topOverlayDp),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorRetryCard(
                                message = uiState.errorMessage,
                                onRetry = onSearchSubmit
                            )
                        }
                    }
                    !uiState.hasSearched -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = topOverlayDp, bottom = bottomContentPadding, start = 24.dp, end = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassCard(shape = RoundedCornerShape(26.dp), tintColor = tokens.cardTint) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Search,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "در میان هزاران بیت بگردید",
                                        fontFamily = AmiriFontFamily,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "عبارتی بنویسید تا هم در سرور آنلاین گنجور و هم در اشعار دانلودشده آفلاین جستجو شود.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    uiState.results.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = topOverlayDp, bottom = bottomContentPadding, start = 24.dp, end = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassCard(shape = RoundedCornerShape(24.dp), tintColor = tokens.cardTint) {
                                Text(
                                    text = "موردی برای «${uiState.query}» پیدا نشد.",
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp)
                                )
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = topOverlayDp + 10.dp,
                                bottom = bottomContentPadding
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item {
                                GlassCard(
                                    shape = RoundedCornerShape(50),
                                    tintColor = tokens.accentTint,
                                    blurRadius = 18.dp
                                ) {
                                    Text(
                                        text = if (uiState.usedOfflineFallback) {
                                            "نتایج آفلاین • ${uiState.results.size.toPersianDigits()} مورد"
                                        } else {
                                            "نتایج آنلاین • ${uiState.results.size.toPersianDigits()} مورد"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            items(uiState.results, key = { it.poemId }) { item ->
                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("search_result_${item.poemId}"),
                                    shape = RoundedCornerShape(20.dp),
                                    tintColor = tokens.cardTint,
                                    onClick = { onResultClick(item) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = item.fullTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (item.excerpt.isNotBlank()) {
                                                Text(
                                                    text = item.excerpt,
                                                    fontFamily = AmiriFontFamily,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        if (item.isOfflineAvailable) {
                                            Icon(
                                                imageVector = Icons.Filled.CloudDone,
                                                contentDescription = "موجود در آفلاین",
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

                            if (uiState.canLoadMore) {
                                item {
                                    OutlinedButton(
                                        onClick = onLoadMore,
                                        enabled = !uiState.isSearching,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("search_load_more")
                                    ) {
                                        if (uiState.isSearching) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(Modifier.width(8.dp))
                                        }
                                        Text("نمایش نتایج بیشتر")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Frosted Search Header & Filters
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .onSizeChanged { topOverlayHeightPx = it.height }
        ) {
            GlassStickyTopBar(
                title = {
                    Text(
                        text = "جستجو در گنجینه",
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            )

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 800.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassSearchBar(
                            query = uiState.query,
                            onQueryChange = onQueryChange,
                            placeholder = "واژه یا مصرع (مثلاً: مژده، عشق، باران)...",
                            testTag = "search_query_input",
                            onSearch = onSearchSubmit,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = onSearchSubmit,
                            enabled = uiState.query.isNotBlank() && !uiState.isSearching,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("search_submit_button")
                        ) {
                            Text("بگرد", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Search Mode Pill Selector
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SearchMode.entries) { mode ->
                            val selected = uiState.searchMode == mode
                            GlassCard(
                                onClick = { onSelectMode(mode) },
                                shape = RoundedCornerShape(50),
                                tintColor = if (selected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.90f)
                                } else {
                                    tokens.barTint
                                },
                                blurRadius = 20.dp,
                                modifier = Modifier.testTag("search_mode_${mode.name}")
                            ) {
                                Text(
                                    text = mode.labelFa,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }

                    // Poet Filter Strip
                    if (uiState.poets.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                SearchFilterPill(
                                    label = "همه شاعران",
                                    selected = uiState.selectedPoet == null,
                                    onClick = { onSelectPoet(null) }
                                )
                            }
                            items(uiState.poets.take(25), key = { "filter_poet_${it.id}" }) { poet ->
                                SearchFilterPill(
                                    label = poet.name,
                                    selected = uiState.selectedPoet?.id == poet.id,
                                    onClick = { onSelectPoet(poet) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    GlassCard(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        tintColor = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        } else {
            tokens.barTint
        },
        blurRadius = 18.dp
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
