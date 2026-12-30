package com.example

import com.example.data.local.VerseEntity
import com.example.data.remote.NetworkModule
import com.example.data.repository.GanjoorMapper
import com.example.domain.model.VerseLayoutType
import com.example.ui.components.toPersianDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GanjoorMapperTest {

    @Test
    fun buildPoemBlocks_pairsHemistichsAndSingleLinesCorrectly() {
        val verses = listOf(
            VerseEntity(remoteId = 1, poemId = 10, vOrder = 1, coupletIndex = 0, versePosition = 0, text = "الا یا ایها الساقی ادر کاسا و ناولها"),
            VerseEntity(remoteId = 2, poemId = 10, vOrder = 2, coupletIndex = 0, versePosition = 1, text = "که عشق آسان نمود اول ولی افتاد مشکل‌ها"),
            VerseEntity(remoteId = 3, poemId = 10, vOrder = 3, coupletIndex = 1, versePosition = 4, text = "مصرع آزاد")
        )

        val blocks = GanjoorMapper.buildPoemBlocksFromEntities(verses)

        assertEquals(2, blocks.size)
        assertEquals(VerseLayoutType.HEMIS_PAIR, blocks[0].layoutType)
        assertEquals("الا یا ایها الساقی ادر کاسا و ناولها", blocks[0].firstText)
        assertEquals("که عشق آسان نمود اول ولی افتاد مشکل‌ها", blocks[0].secondText)
        assertEquals(VerseLayoutType.SINGLE_LINE, blocks[1].layoutType)
        assertEquals("مصرع آزاد", blocks[1].firstText)
        assertNull(blocks[1].secondText)
    }

    @Test
    fun resolveGanjoorUrl_handlesRelativeAndAbsolutePaths() {
        assertEquals(
            "https://api.ganjoor.net/api/ganjoor/poet/image/hafez.gif",
            NetworkModule.resolveGanjoorUrl("/api/ganjoor/poet/image/hafez.gif")
        )
        assertEquals(
            "https://cdn.ganjoor.net/audio/1.mp3",
            NetworkModule.resolveGanjoorUrl("https://cdn.ganjoor.net/audio/1.mp3")
        )
        assertNull(NetworkModule.resolveGanjoorUrl(null))
    }

    @Test
    fun toPersianDigits_convertsAsciiDigits() {
        assertEquals("۱.۰.۴", "1.0.4".toPersianDigits())
        assertEquals("۴۹۵ غزل", "495 غزل".toPersianDigits())
    }
}
