package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ReaderSettings
import com.example.domain.model.DownloadStatus
import com.example.domain.model.DownloadTaskProgress
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.ReadingTheme
import java.io.File
import java.util.Locale

fun String.toPersianDigits(): String {
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(persianDigits[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.toPersianDigits(): String = this.toString().toPersianDigits()

fun formatCompactSize(bytes: Long): String {
    if (bytes <= 0L) return ""
    return when {
        bytes < 1024L -> "${bytes.toString().toPersianDigits()} بایت"
        bytes < 1_048_576L -> {
            val kb = (bytes / 1024L).coerceAtLeast(1L)
            "${kb.toString().toPersianDigits()} کیلوبایت"
        }
        else -> {
            val mb = bytes.toDouble() / 1_048_576.0
            val formatted = String.format(Locale.US, "%.1f", mb)
            "${formatted.toPersianDigits()} مگابایت"
        }
    }
}

@Composable
fun OrnamentalDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val centerY = size.height / 2f
        val centerX = size.width / 2f
        val diamondHalf = 4.5.dp.toPx()
        val gap = 10.dp.toPx()

        if (centerX - gap > 0f) {
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, color),
                    startX = 0f,
                    endX = centerX - gap
                ),
                start = Offset(0f, centerY),
                end = Offset(centerX - gap, centerY),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(color, Color.Transparent),
                    startX = centerX + gap,
                    endX = size.width
                ),
                start = Offset(centerX + gap, centerY),
                end = Offset(size.width, centerY),
                strokeWidth = 1.dp.toPx()
            )
        }

        val diamond = Path().apply {
            moveTo(centerX, centerY - diamondHalf)
            lineTo(centerX + diamondHalf, centerY)
            lineTo(centerX, centerY + diamondHalf)
            lineTo(centerX - diamondHalf, centerY)
            close()
        }
        drawPath(diamond, color = color)

        val dotRadius = 1.8.dp.toPx()
        drawCircle(color = color, radius = dotRadius, center = Offset(centerX - gap - 3.dp.toPx(), centerY))
        drawCircle(color = color, radius = dotRadius, center = Offset(centerX + gap + 3.dp.toPx(), centerY))
    }
}

@Composable
fun PoetAvatar(
    name: String,
    imageUrl: String?,
    size: Dp = 56.dp,
    highlightRing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val initial = name.trim().firstOrNull()?.toString() ?: "گ"
    val model: Any? = remember(imageUrl) {
        when {
            imageUrl.isNullOrBlank() -> null
            imageUrl.startsWith("/") -> File(imageUrl).takeIf { it.exists() }
            else -> imageUrl
        }
    }
    val borderBrush = if (highlightRing) {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.tertiary,
                MaterialTheme.colorScheme.primary
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                tokens.borderTop,
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
            )
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        tokens.elevatedCardTint
                    )
                )
            )
            .border(
                width = if (highlightRing) 2.2.dp else 1.2.dp,
                brush = borderBrush,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            fontFamily = AmiriFontFamily,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold
        )
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = "تصویر $name",
                modifier = Modifier
                    .size(size)
                    .padding(if (highlightRing) 2.dp else 1.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun BundledArtworkBanner(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun DownloadStatusPill(
    status: DownloadStatus,
    poemCount: Int = 0,
    modifier: Modifier = Modifier
) {
    if (status == DownloadStatus.NONE && poemCount == 0) return
    val isComplete = status == DownloadStatus.COMPLETE
    val containerColor = if (isComplete) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f)
    }
    val contentColor = if (isComplete) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val label = if (isComplete) {
        "آفلاین • ${poemCount.toPersianDigits()}"
    } else {
        "جزئی • ${poemCount.toPersianDigits()}"
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(0.6.dp, LocalGlassTokens.current.borderTop.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isComplete) Icons.Filled.CloudDone else Icons.Filled.DownloadForOffline,
                contentDescription = label,
                modifier = Modifier.size(12.dp),
                tint = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PoemUpdateBadge(
    label: String = "آپدیت موجود",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Update,
                contentDescription = label,
                modifier = Modifier.size(12.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PackageSizeBadge(
    sizeBytes: Long,
    modifier: Modifier = Modifier
) {
    val label = formatCompactSize(sizeBytes)
    if (label.isBlank()) return
    val isUltraFast = sizeBytes <= 1_048_576L
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = LocalGlassTokens.current.elevatedCardTint,
        border = BorderStroke(0.6.dp, LocalGlassTokens.current.borderTop.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (isUltraFast) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(11.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ActiveDownloadsBanner(
    downloads: Map<String, DownloadTaskProgress>,
    onCancel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = downloads.values.filter { !it.isFinished }
    val tokens = LocalGlassTokens.current
    AnimatedVisibility(
        visible = active.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            active.forEach { task ->
                val rawProgress = when {
                    task.isPackageMode && task.totalBytes > 0L ->
                        (task.bytesDownloaded.toFloat() / task.totalBytes.toFloat()).coerceIn(0f, 1f)
                    task.totalPoems > 0 ->
                        (task.completedPoems.toFloat() / task.totalPoems.toFloat()).coerceIn(0f, 1f)
                    else -> -1f
                }
                val animatedProgress by animateFloatAsState(
                    targetValue = if (rawProgress >= 0f) rawProgress else 0f,
                    label = "downloadProgress"
                )
                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    tintColor = tokens.sheetTint,
                    blurRadius = 26.dp,
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            if (task.errorMessage != null) MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            tokens.borderBottom
                        )
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (task.isPackageMode && task.errorMessage == null) {
                                        Icon(
                                            imageVector = Icons.Filled.Bolt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                val subtitle = task.errorMessage ?: when {
                                    task.isPackageMode && task.totalBytes > 0L -> {
                                        "${formatCompactSize(task.bytesDownloaded)} از ${formatCompactSize(task.totalBytes)} • ${task.currentPoemTitle}"
                                    }
                                    task.totalPoems > 0 -> {
                                        "${task.completedPoems.toPersianDigits()} از ${task.totalPoems.toPersianDigits()} شعر • ${task.currentPoemTitle}"
                                    }
                                    else -> task.currentPoemTitle
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (task.errorMessage != null) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (rawProgress >= 0f && task.errorMessage == null) {
                                Text(
                                    text = "${(rawProgress * 100).toInt().toPersianDigits()}٪",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                            IconButton(
                                onClick = { onCancel(task.targetKey) },
                                modifier = Modifier.testTag("cancel_download_${task.targetKey}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "لغو دانلود",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (rawProgress >= 0f && task.errorMessage == null) {
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            )
                        } else if (task.errorMessage == null) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReaderAppearanceDialog(
    settings: ReaderSettings,
    onDismiss: () -> Unit,
    onSelectTheme: (ReadingTheme) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onClassicSerifChange: (Boolean) -> Unit,
    onSideBySideChange: (Boolean) -> Unit,
    onShowNumbersChange: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    GlassModalBottomSheet(onDismissRequest = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Text(
                        text = "تنظیمات ظاهر و مطالعه",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "شخصی‌سازی تم شیشه‌ای و قلم ابیات",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "تم شیشه‌ای برنامه",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReadingTheme.entries.forEach { theme ->
                        val selected = settings.readingTheme == theme
                        val isDayTheme = theme == ReadingTheme.DAY
                        val previewBg = if (isDayTheme) Color(0xFFF5E6CC) else Color(0xFF161824)
                        val previewAccent = if (isDayTheme) Color(0xFF0C5A5F) else Color(0xFFE8C073)

                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_chip_${theme.name}"),
                            shape = RoundedCornerShape(20.dp),
                            tintColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                tokens.cardTint
                            },
                            borderWidth = if (selected) 1.6.dp else 1.dp,
                            borderBrush = if (selected) {
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
                                    )
                                )
                            } else null,
                            onClick = { onSelectTheme(theme) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(previewBg)
                                        .border(1.dp, previewAccent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isDayTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = null,
                                        tint = previewAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = theme.labelFa,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            GlassCard(
                shape = RoundedCornerShape(20.dp),
                tintColor = tokens.cardTint
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "اندازه قلم ابیات",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                        ) {
                            Text(
                                text = "${settings.poemFontSizeSp.toInt().toPersianDigits()} واحد",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Slider(
                        value = settings.poemFontSizeSp,
                        onValueChange = onFontSizeChange,
                        valueRange = 14f..28f,
                        steps = 6,
                        modifier = Modifier.testTag("font_size_slider")
                    )
                }
            }

            GlassCard(
                shape = RoundedCornerShape(20.dp),
                tintColor = tokens.cardTint
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    SettingSwitchRow(
                        title = "قلم کلاسیک ادبی (امیری)",
                        checked = settings.useClassicSerifForPoetry,
                        onCheckedChange = onClassicSerifChange,
                        testTag = "switch_classic_font"
                    )
                    SettingSwitchRow(
                        title = "دو مصرع در یک سطر (صفحه عریض)",
                        checked = settings.sideBySideCouplets,
                        onCheckedChange = onSideBySideChange,
                        testTag = "switch_side_by_side"
                    )
                    SettingSwitchRow(
                        title = "شماره‌گذاری ابیات",
                        checked = settings.showCoupletNumbers,
                        onCheckedChange = onShowNumbersChange,
                        testTag = "switch_couplet_numbers"
                    )
                }
            }

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("close_appearance_dialog")
            ) {
                Text("تایید و بستن", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun ErrorRetryCard(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        tintColor = LocalGlassTokens.current.elevatedCardTint
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("retry_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("تلاش مجدد", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun GanjoorVersionFooter(
    versionName: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OrnamentalDivider(modifier = Modifier.padding(horizontal = 64.dp))
        GlassCard(
            shape = RoundedCornerShape(50),
            tintColor = LocalGlassTokens.current.cardTint,
            blurRadius = 18.dp,
            onClick = onClick
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "گنجینه • نسخه ${versionName.toPersianDigits()} • متصل به گنجور آزاد",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
