package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.update.AppUpdateInfo
import com.example.update.AppUpdateManager
import com.example.update.UpdateUiState
import java.io.File

@Composable
fun AppUpdateBanner(
    updateState: UpdateUiState,
    dismissedVersionCode: Int,
    onDownload: (AppUpdateInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: (File, AppUpdateInfo) -> Unit,
    onDismiss: (Int) -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = when (updateState) {
        is UpdateUiState.UpdateAvailable -> updateState.info.versionCode != dismissedVersionCode
        is UpdateUiState.Downloading -> true
        is UpdateUiState.ReadyToInstall -> true
        else -> false
    }

    AnimatedVisibility(visible = visible, modifier = modifier) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clickable(onClick = onOpenDetails)
                .testTag("app_update_banner"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
        ) {
            when (updateState) {
                is UpdateUiState.UpdateAvailable -> {
                    val info = updateState.info
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SystemUpdate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = "نسخه جدید گنجینه آماده است (${info.versionName.toPersianDigits()})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    val sizeLabel = buildString {
                                        append("حجم بهینه برای گوشی شما: ")
                                        append(info.sizeMbText.toPersianDigits())
                                        info.savingsPercent?.let {
                                            append(" (٪${it.toPersianDigits()} سبک‌تر)")
                                        }
                                    }
                                    Text(
                                        text = sizeLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDismiss(info.versionCode) },
                                modifier = Modifier.testTag("dismiss_update_banner")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "بستن اعلان بروزرسانی",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onDownload(info) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("banner_start_update_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("بروزرسانی درون‌برنامه‌ای")
                            }
                            TextButton(onClick = onOpenDetails) {
                                Text("جزئیات")
                            }
                        }
                    }
                }

                is UpdateUiState.Downloading -> {
                    val progress = if (updateState.totalBytes > 0) {
                        (updateState.downloadedBytes.toFloat() / updateState.totalBytes.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    val percent = (progress * 100).toInt()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "در حال دانلود گنجینه ${updateState.info.versionName.toPersianDigits()} (${percent.toPersianDigits()}٪)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "${AppUpdateManager.formatBytes(updateState.downloadedBytes)} از ${AppUpdateManager.formatBytes(updateState.totalBytes)}".toPersianDigits(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            IconButton(onClick = onCancelDownload) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "لغو دانلود بروزرسانی",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }

                is UpdateUiState.ReadyToInstall -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (updateState.needsInstallPermission) {
                                "برای نصب خودکار، اجازه نصب از این برنامه را در تنظیمات تایید کنید."
                            } else {
                                "بروزرسانی ${updateState.info.versionName.toPersianDigits()} دانلود شد و آماده نصب است."
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Button(
                            onClick = { onInstall(updateState.apkFile, updateState.info) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("banner_install_update_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.InstallMobile,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (updateState.needsInstallPermission) "باز کردن تنظیمات و نصب" else "نصب نسخه جدید")
                        }
                    }
                }

                else -> Unit
            }
        }
    }
}

@Composable
fun AppUpdateDialog(
    updateState: UpdateUiState,
    githubRepo: String,
    autoCheckEnabled: Boolean,
    onDismiss: () -> Unit,
    onAutoCheckChange: (Boolean) -> Unit,
    onCheckNow: (String) -> Unit,
    onDownload: (AppUpdateInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: (File, AppUpdateInfo) -> Unit
) {
    var repoInput by remember(githubRepo) { mutableStateOf(githubRepo) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text("بروزرسانی خودکار گنجینه", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نسخه فعلی نصب‌شده",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${BuildConfig.VERSION_NAME.toPersianDigits()} (ساخت ${BuildConfig.VERSION_CODE.toPersianDigits()})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                when (updateState) {
                    is UpdateUiState.Checking -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("در حال بررسی آخرین نسخه در گیت‌هاب...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    is UpdateUiState.UpToDate -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "برنامه به‌روز است (نسخه ${updateState.currentVersionName.toPersianDigits()}).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    is UpdateUiState.UpdateAvailable -> {
                        val info = updateState.info
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "نسخه جدید: ${info.versionName.toPersianDigits()} (ساخت ${info.versionCode.toPersianDigits()})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "نسخه بهینه‌شده: ${info.selectedAsset.abi} • حجم: ${info.sizeMbText.toPersianDigits()}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                info.savingsPercent?.let {
                                    Text(
                                        text = "٪${it.toPersianDigits()} کم‌حجم‌تر از نسخه عمومی",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (info.notes.isNotBlank()) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Text(
                                        text = info.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { onDownload(info) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dialog_download_update_button")
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("دانلود کم‌حجم و نصب")
                                }
                            }
                        }
                    }

                    is UpdateUiState.Downloading -> {
                        val progress = if (updateState.totalBytes > 0) {
                            (updateState.downloadedBytes.toFloat() / updateState.totalBytes.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "در حال دانلود (${(progress * 100).toInt().toPersianDigits()}٪): ${AppUpdateManager.formatBytes(updateState.downloadedBytes)} / ${AppUpdateManager.formatBytes(updateState.totalBytes)}".toPersianDigits(),
                                style = MaterialTheme.typography.bodySmall
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                            OutlinedButton(
                                onClick = onCancelDownload,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("لغو دانلود")
                            }
                        }
                    }

                    is UpdateUiState.ReadyToInstall -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (updateState.needsInstallPermission) {
                                    "برای ادامه، مجوز «نصب از منابع ناشناس» را برای گنجینه فعال کنید."
                                } else {
                                    "فایل بروزرسانی ${updateState.info.versionName.toPersianDigits()} آماده نصب است."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = { onInstall(updateState.apkFile, updateState.info) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dialog_install_update_button")
                            ) {
                                Icon(Icons.Filled.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (updateState.needsInstallPermission) "باز کردن تنظیمات نصب" else "نصب نسخه جدید")
                            }
                        }
                    }

                    is UpdateUiState.Error -> {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = updateState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    UpdateUiState.Idle -> Unit
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                OutlinedTextField(
                    value = repoInput,
                    onValueChange = { repoInput = it },
                    label = { Text("مخزن گیت‌هاب (owner/repo)") },
                    placeholder = { Text("مثلاً: bardia/ganjineh") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_repo_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAutoCheckChange(!autoCheckEnabled) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "بررسی خودکار هنگام اجرا",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = autoCheckEnabled,
                        onCheckedChange = onAutoCheckChange,
                        modifier = Modifier.testTag("switch_auto_update")
                    )
                }

                OutlinedButton(
                    onClick = { onCheckNow(repoInput) },
                    enabled = updateState !is UpdateUiState.Checking && updateState !is UpdateUiState.Downloading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("check_update_now_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("بررسی بروزرسانی")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_update_dialog")
            ) {
                Text("بستن")
            }
        }
    )
}
