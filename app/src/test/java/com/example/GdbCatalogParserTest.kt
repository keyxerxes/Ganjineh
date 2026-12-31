package com.example

import com.example.data.download.GdbCatalogParser
import com.example.domain.model.DownloadStatus
import com.example.domain.model.Poet
import com.example.ui.components.formatCompactSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GdbCatalogParserTest {

    @Test
    fun parseXml_parsesOfficialGanjoorEntriesAndSkipsInvalidUrls() {
        val sampleXml = "\uFEFF<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
            "<DesktopGanjoorGDBList>\n" +
            "  <gdb>\n" +
            "    <CatName>حافظ</CatName>\n" +
            "    <PoetID>2</PoetID>\n" +
            "    <CatID>9</CatID>\n" +
            "    <DownloadUrl>https://i.ganjoor.net/android/gdb/hafez.zip</DownloadUrl>\n" +
            "    <FileExt>.zip</FileExt>\n" +
            "    <ImageUrl>https://i.ganjoor.net/android/img/2.png</ImageUrl>\n" +
            "    <FileSizeInByte>346112</FileSizeInByte>\n" +
            "    <LowestPoemID>2130</LowestPoemID>\n" +
            "    <PubDate>2026-12-26</PubDate>\n" +
            "  </gdb>\n" +
            "  <gdb>\n" +
            "    <CatName>بدURL</CatName>\n" +
            "    <PoetID>999</PoetID>\n" +
            "    <CatID>999</CatID>\n" +
            "    <DownloadUrl>file:///etc/passwd</DownloadUrl>\n" +
            "  </gdb>\n" +
            "</DesktopGanjoorGDBList>"

        val entries = GdbCatalogParser.parseXml(sampleXml)
        assertEquals(1, entries.size)
        val hafez = entries.first()
        assertEquals(2, hafez.poetId)
        assertEquals(9, hafez.catId)
        assertEquals("حافظ", hafez.catName)
        assertEquals("https://i.ganjoor.net/android/gdb/hafez.zip", hafez.downloadUrl)
        assertEquals("https://i.ganjoor.net/android/img/2.png", hafez.imageUrl)
        assertEquals(346112L, hafez.fileSizeBytes)
        assertEquals("2026-12-26", hafez.pubDate)
    }

    @Test
    fun poet_hasPoemUpdate_detectsNewerRemotePubDate() {
        val base = Poet(
            id = 2,
            name = "حافظ",
            nickname = "لسان‌الغیب",
            description = null,
            fullUrl = null,
            imageUrl = "https://example.com/2.png",
            rootCatId = 9,
            birthYearLHijri = 726,
            deathYearLHijri = 792,
            downloadStatus = DownloadStatus.COMPLETE,
            downloadedPoemCount = 500,
            gdbDownloadUrl = "https://i.ganjoor.net/android/gdb/hafez.zip",
            gdbSizeBytes = 346112L,
            remotePubDate = "2026-12-26",
            installedPubDate = "2026-11-10"
        )
        assertTrue(base.hasPoemUpdate)
        assertFalse(base.copy(installedPubDate = "2026-12-26").hasPoemUpdate)
        assertFalse(base.copy(installedPubDate = "2027-01-01").hasPoemUpdate)
        assertFalse(base.copy(installedPubDate = null).hasPoemUpdate)
    }

    @Test
    fun poet_preferredAvatarModel_prefersLocalFile() {
        val poet = Poet(
            id = 2,
            name = "حافظ",
            nickname = null,
            description = null,
            fullUrl = null,
            imageUrl = "https://example.com/2.png",
            rootCatId = 9,
            birthYearLHijri = null,
            deathYearLHijri = null,
            downloadStatus = DownloadStatus.COMPLETE,
            downloadedPoemCount = 100,
            localAvatarPath = "/data/user/0/app/files/poet_avatars/2.png"
        )
        assertEquals("/data/user/0/app/files/poet_avatars/2.png", poet.preferredAvatarModel)
        assertEquals("https://example.com/2.png", poet.copy(localAvatarPath = null).preferredAvatarModel)
    }

    @Test
    fun formatCompactSize_formatsInPersianDigits() {
        assertEquals("", formatCompactSize(0L))
        assertEquals("۳۳۸ کیلوبایت", formatCompactSize(338L * 1024L))
        assertEquals("۱.۵ مگابایت", formatCompactSize((1.5 * 1_048_576).toLong()))
    }
}
