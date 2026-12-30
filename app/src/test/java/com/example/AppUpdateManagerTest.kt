package com.example

import com.example.update.AppUpdateManager
import com.example.update.ReleaseApkAsset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun selectBestApkForDevice_prefersMatchingAbiOverUniversal() {
        val assets = listOf(
            ReleaseApkAsset("ganjineh-v1.0.2-universal.apk", "https://example.com/u.apk", 18_000_000L, "universal"),
            ReleaseApkAsset("ganjineh-v1.0.2-arm64-v8a.apk", "https://example.com/a64.apk", 7_500_000L, "arm64-v8a"),
            ReleaseApkAsset("ganjineh-v1.0.2-armeabi-v7a.apk", "https://example.com/a32.apk", 6_800_000L, "armeabi-v7a")
        )

        val arm64Choice = AppUpdateManager.selectBestApkForDevice(assets, arrayOf("arm64-v8a", "armeabi-v7a"))
        assertEquals("arm64-v8a", arm64Choice?.abi)

        val arm32Choice = AppUpdateManager.selectBestApkForDevice(assets, arrayOf("armeabi-v7a"))
        assertEquals("armeabi-v7a", arm32Choice?.abi)

        val fallbackChoice = AppUpdateManager.selectBestApkForDevice(assets, arrayOf("mips"))
        assertEquals("universal", fallbackChoice?.abi)
    }

    @Test
    fun isNewerVersion_comparesBuildCodeAndSemVer() {
        assertTrue(AppUpdateManager.isNewerVersion(remoteCode = 5, remoteVersionName = "1.0.4", currentCode = 4, currentVersionName = "1.0.3"))
        assertFalse(AppUpdateManager.isNewerVersion(remoteCode = 4, remoteVersionName = "1.0.3", currentCode = 4, currentVersionName = "1.0.3"))
        assertTrue(AppUpdateManager.isNewerVersion(remoteCode = 0, remoteVersionName = "1.1.0", currentCode = 4, currentVersionName = "1.0.9"))
        assertFalse(AppUpdateManager.isNewerVersion(remoteCode = 0, remoteVersionName = "1.0.2", currentCode = 4, currentVersionName = "1.0.3"))
    }

    @Test
    fun parseBuildCode_and_normalizeRepoSlug_workProperly() {
        assertEquals(12, AppUpdateManager.parseBuildCode("گنجینه v1.0.11 (Build 12)"))
        assertEquals(0, AppUpdateManager.parseBuildCode("Release v1.0.0"))
        assertEquals("user/ganjineh", AppUpdateManager.normalizeRepoSlug("https://github.com/user/ganjineh/"))
        assertEquals("user/ganjineh", AppUpdateManager.normalizeRepoSlug("  user/ganjineh  "))
    }
}
