package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.PoemDetail
import com.example.ui.components.BundledArtworkBanner
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassModalBottomSheet
import com.example.ui.components.GlassStickyTopBar
import com.example.ui.components.LocalRootHazeState
import com.example.ui.components.OrnamentalDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.viewmodel.FaalUiState
import dev.chrisbanes.haze.hazeSource

private val quickIntentions = listOf(
    "گشایش کار",
    "عشق و مهر",
    "سفر و راه",
    "آرامش دل",
    "سلامتی"
)

@Composable
fun FaalScreen(
    uiState: FaalUiState,
    onIntentionChange: (String) -> Unit,
    onTakeFaal: () -> Unit,
    onTakeRandom: () -> Unit,
    onOpenResultSheet: () -> Unit,
    onDismissResultSheet: () -> Unit,
    onOpenPoem: (Int) -> Unit,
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = topOverlayDp + 10.dp,
                    bottom = bottomContentPadding
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    GlassCard(
                        shape = RoundedCornerShape(28.dp),
                        tintColor = tokens.elevatedCardTint,
                        blurRadius = 26.dp,
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                tokens.borderTop,
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)
                            )
                        )
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(178.dp)
                            ) {
                                BundledArtworkBanner(
                                    drawableRes = R.drawable.img_hafez_night_1798695335194,
                                    contentDescription = "شب شیراز و دیوان حافظ",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color(0x22080E1E),
                                                    Color(0x99080E1E),
                                                    Color(0xDD080E1E)
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "ای حافظ شیرازی، تو محرم هر رازی",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 23.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFF4D6),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "در دل نیت کنید و با آرامش تفأل بزنید",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFE0DACB)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(quickIntentions) { suggestion ->
                                        val selected = uiState.intention == suggestion
                                        GlassCard(
                                            onClick = { onIntentionChange(suggestion) },
                                            shape = RoundedCornerShape(50),
                                            tintColor = if (selected) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                            } else {
                                                tokens.cardTint
                                            },
                                            blurRadius = 18.dp,
                                            borderBrush = if (selected) {
                                                Brush.verticalGradient(
                                                    listOf(
                                                        MaterialTheme.colorScheme.primary,
                                                        tokens.borderBottom
                                                    )
                                                )
                                            } else null
                                        ) {
                                            Text(
                                                text = suggestion,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = uiState.intention,
                                    onValueChange = onIntentionChange,
                                    label = { Text("نیت دل (اختیاری)") },
                                    placeholder = { Text("مثلاً: گشایش کار، سفر، آرامش دل...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = tokens.cardTint,
                                        unfocusedContainerColor = tokens.cardTint,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = tokens.borderTop
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("faal_intention_input")
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onTakeFaal,
                                        enabled = !uiState.isLoading,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .weight(1.25f)
                                            .height(50.dp)
                                            .testTag("take_faal_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("گرفتن فال حافظ", fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = onTakeRandom,
                                        enabled = !uiState.isLoading,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .testTag("take_random_poem_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Casino,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("شعر تصادفی")
                                    }
                                }
                            }
                        }
                    }
                }

                // Loading / Error / Quick Re-open Card for Latest Faal Result
                item {
                    AnimatedVisibility(visible = uiState.isLoading || uiState.errorMessage != null || uiState.currentPoem != null) {
                        when {
                            uiState.isLoading -> GlassCard(
                                shape = RoundedCornerShape(24.dp),
                                tintColor = tokens.cardTint
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(22.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.4.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("در حال گشودن دیوان خواجه...")
                                }
                            }
                            uiState.errorMessage != null -> ErrorRetryCard(
                                message = uiState.errorMessage,
                                onRetry = if (uiState.isRandomMode) onTakeRandom else onTakeFaal
                            )
                            uiState.currentPoem != null -> {
                                val poem = uiState.currentPoem
                                GlassCard(
                                    shape = RoundedCornerShape(24.dp),
                                    tintColor = tokens.accentTint,
                                    onClick = onOpenResultSheet,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reopen_faal_sheet_card")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = if (uiState.isRandomMode) "آخرین شعر تصادفی" else "پاسخ فال آماده است",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = poem.fullTitle,
                                                fontFamily = AmiriFontFamily,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Button(
                                            onClick = onOpenResultSheet,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text("مشاهده در پنل", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.history.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "تاریخچه تفأل‌های اخیر",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    items(uiState.history, key = { it.id }) { entry ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            tintColor = tokens.cardTint,
                            onClick = { onOpenPoem(entry.poemId) }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = entry.poemTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (entry.intention.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f)
                                        ) {
                                            Text(
                                                text = entry.intention,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = entry.firstCouplet,
                                    fontFamily = AmiriFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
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

        // Sticky Frosted Top Bar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .onSizeChanged { topOverlayHeightPx = it.height }
        ) {
            GlassStickyTopBar(
                title = {
                    Text(
                        text = "فال حافظ و شعر تصادفی",
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            )
        }
    }

    // iOS Frosted Bottom Sheet displaying the Faal / Random Poem Result
    val resultPoem = uiState.currentPoem
    if (uiState.showResultSheet && resultPoem != null) {
        FaalResultFrostedSheet(
            poem = resultPoem,
            intention = uiState.intention,
            isOfflineFallback = uiState.isOfflineResult,
            isRandomMode = uiState.isRandomMode,
            onDismiss = onDismissResultSheet,
            onRetake = {
                if (uiState.isRandomMode) onTakeRandom() else onTakeFaal()
            },
            onOpenFullPoem = {
                onDismissResultSheet()
                onOpenPoem(resultPoem.id)
            }
        )
    }
}

@Composable
private fun FaalResultFrostedSheet(
    poem: PoemDetail,
    intention: String,
    isOfflineFallback: Boolean,
    isRandomMode: Boolean,
    onDismiss: () -> Unit,
    onRetake: () -> Unit,
    onOpenFullPoem: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    GlassModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                    border = BorderStroke(0.6.dp, tokens.borderTop)
                ) {
                    Text(
                        text = if (isRandomMode) "شعر تصادفی" else "پاسخ فال حافظ",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!isRandomMode && intention.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = tokens.cardTint
                        ) {
                            Text(
                                text = "نیت: $intention",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    if (isOfflineFallback) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text("آفلاین", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            Text(
                text = poem.fullTitle,
                fontFamily = AmiriFontFamily,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            OrnamentalDivider(modifier = Modifier.padding(horizontal = 24.dp))

            GlassCard(
                shape = RoundedCornerShape(22.dp),
                tintColor = tokens.cardTint,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    poem.blocks.take(5).forEach { block ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = block.firstText,
                                fontFamily = AmiriFontFamily,
                                fontSize = 19.sp,
                                lineHeight = 32.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            if (!block.secondText.isNullOrBlank()) {
                                Text(
                                    text = block.secondText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 19.sp,
                                    lineHeight = 32.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    if (poem.blocks.size > 5) {
                        Text(
                            text = "•••",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenFullPoem,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1.45f)
                        .height(48.dp)
                        .testTag("open_faal_full_poem_button")
                ) {
                    Text("مطالعه کامل و خوانش صوتی", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                }

                OutlinedButton(
                    onClick = onRetake,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(48.dp)
                ) {
                    Text(if (isRandomMode) "شعر دیگر" else "فال مجدد")
                }
            }
        }
    }
}
