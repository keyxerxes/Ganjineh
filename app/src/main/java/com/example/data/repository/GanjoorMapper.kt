package com.example.data.repository

import androidx.core.text.HtmlCompat
import com.example.data.local.CategoryEntity
import com.example.data.local.PoemEntity
import com.example.data.local.PoetEntity
import com.example.data.local.VerseEntity
import com.example.data.remote.GanjoorCatDto
import com.example.data.remote.GanjoorCommentDto
import com.example.data.remote.GanjoorPoemCompleteDto
import com.example.data.remote.GanjoorPoetDto
import com.example.data.remote.GanjoorRecitationDto
import com.example.data.remote.GanjoorVerseDto
import com.example.data.remote.NetworkModule
import com.example.domain.model.BreadcrumbItem
import com.example.domain.model.DownloadStatus
import com.example.domain.model.PoemBlock
import com.example.domain.model.PoemComment
import com.example.domain.model.PoemDetail
import com.example.domain.model.Poet
import com.example.domain.model.RecitationTrack
import com.example.domain.model.VerseLayoutType

object GanjoorMapper {

    fun poetDtoToEntity(dto: GanjoorPoetDto, existing: PoetEntity? = null): PoetEntity =
        PoetEntity(
            id = dto.id,
            name = dto.name.ifBlank { "شاعر ناشناس" },
            nickname = dto.nickname ?: existing?.nickname,
            description = dto.description ?: existing?.description,
            fullUrl = dto.fullUrl ?: existing?.fullUrl,
            imageUrl = NetworkModule.resolveGanjoorUrl(dto.imageUrl) ?: existing?.imageUrl,
            rootCatId = if (dto.rootCatId != 0) dto.rootCatId else (existing?.rootCatId ?: 0),
            birthYearLHijri = dto.birthYearInLHijri ?: existing?.birthYearLHijri,
            deathYearLHijri = dto.deathYearInLHijri ?: existing?.deathYearLHijri,
            downloadStatus = existing?.downloadStatus ?: DownloadStatus.NONE.name,
            downloadedPoemCount = existing?.downloadedPoemCount ?: 0,
            lastUpdatedMillis = System.currentTimeMillis(),
            gdbDownloadUrl = existing?.gdbDownloadUrl,
            gdbSizeBytes = existing?.gdbSizeBytes ?: 0L,
            remotePubDate = existing?.remotePubDate,
            installedPubDate = existing?.installedPubDate,
            localAvatarPath = existing?.localAvatarPath
        )

    fun poetEntityToDomain(entity: PoetEntity): Poet =
        Poet(
            id = entity.id,
            name = entity.name,
            nickname = entity.nickname,
            description = entity.description,
            fullUrl = entity.fullUrl,
            imageUrl = entity.imageUrl,
            rootCatId = entity.rootCatId,
            birthYearLHijri = entity.birthYearLHijri,
            deathYearLHijri = entity.deathYearLHijri,
            downloadStatus = DownloadStatus.fromString(entity.downloadStatus),
            downloadedPoemCount = entity.downloadedPoemCount,
            gdbDownloadUrl = entity.gdbDownloadUrl,
            gdbSizeBytes = entity.gdbSizeBytes,
            remotePubDate = entity.remotePubDate,
            installedPubDate = entity.installedPubDate,
            localAvatarPath = entity.localAvatarPath
        )

    fun poetDtoToDomain(dto: GanjoorPoetDto, existing: PoetEntity? = null): Poet =
        poetEntityToDomain(poetDtoToEntity(dto, existing))

    fun serializeBreadcrumbs(cat: GanjoorCatDto): String {
        val ancestors = cat.ancestors.orEmpty()
        return ancestors.joinToString("||") { "${it.id}::${it.title.replace("||", " ").replace("::", " ")}" }
    }

    fun deserializeBreadcrumbs(serialized: String): List<BreadcrumbItem> {
        if (serialized.isBlank()) return emptyList()
        return serialized.split("||").mapNotNull { token ->
            val parts = token.split("::", limit = 2)
            val id = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val title = parts.getOrNull(1).orEmpty()
            BreadcrumbItem(id = id, title = title)
        }
    }

    fun catDtoToEntity(
        cat: GanjoorCatDto,
        poetId: Int,
        parentId: Int?,
        sortOrder: Int = 0,
        isDownloaded: Boolean = false
    ): CategoryEntity {
        return CategoryEntity(
            id = cat.id,
            poetId = poetId,
            parentId = parentId,
            title = cat.title,
            fullUrl = cat.fullUrl,
            description = cat.description,
            ancestorsSerialized = serializeBreadcrumbs(cat),
            isDownloaded = isDownloaded,
            poemCount = cat.poems?.size ?: 0,
            sortOrder = sortOrder
        )
    }

    fun stripHtml(html: String?): String {
        if (html.isNullOrBlank()) return ""
        return HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT)
            .toString()
            .trim()
    }

    fun poemDtoToEntity(dto: GanjoorPoemCompleteDto, isDownloaded: Boolean): PoemEntity {
        val poet = dto.category?.poet
        val cat = dto.category?.cat
        val firstSection = dto.sections?.firstOrNull()
        val versesText = dto.plainText?.takeIf { it.isNotBlank() }
            ?: dto.verses.orEmpty().sortedBy { it.vOrder }.joinToString("\n") { it.text }

        return PoemEntity(
            id = dto.id,
            catId = cat?.id ?: 0,
            poetId = poet?.id ?: 0,
            poetName = poet?.name ?: extractPoetNameFromFullTitle(dto.fullTitle),
            categoryTitle = cat?.title ?: "",
            title = dto.title,
            fullTitle = dto.fullTitle ?: dto.title,
            fullUrl = dto.fullUrl,
            plainText = versesText,
            poemSummary = dto.poemSummary,
            metre = firstSection?.ganjoorMetre?.rhythm ?: firstSection?.ganjoorMetre?.name,
            rhymeLetters = firstSection?.rhymeLetters,
            poemFormat = firstSection?.poemFormat,
            sourceName = dto.sourceName,
            nextPoemId = dto.next?.id,
            nextPoemTitle = dto.next?.title,
            prevPoemId = dto.previous?.id,
            prevPoemTitle = dto.previous?.title,
            isDownloaded = isDownloaded,
            savedAtMillis = System.currentTimeMillis()
        )
    }

    fun verseDtosToEntities(poemId: Int, verses: List<GanjoorVerseDto>): List<VerseEntity> =
        verses.sortedBy { it.vOrder }.map { v ->
            VerseEntity(
                remoteId = v.id,
                poemId = poemId,
                vOrder = v.vOrder,
                coupletIndex = v.coupletIndex,
                versePosition = v.versePosition,
                text = v.text.trim()
            )
        }

    fun buildPoemBlocksFromEntities(verses: List<VerseEntity>): List<PoemBlock> {
        if (verses.isEmpty()) return emptyList()
        val sorted = verses.sortedBy { it.vOrder }
        val blocks = mutableListOf<PoemBlock>()
        var i = 0
        while (i < sorted.size) {
            val current = sorted[i]
            when (current.versePosition) {
                0 -> {
                    val next = sorted.getOrNull(i + 1)
                    if (next != null && next.versePosition == 1 && next.coupletIndex == current.coupletIndex) {
                        blocks.add(
                            PoemBlock(
                                coupletIndex = current.coupletIndex,
                                layoutType = VerseLayoutType.HEMIS_PAIR,
                                firstText = current.text,
                                secondText = next.text
                            )
                        )
                        i += 2
                    } else {
                        blocks.add(
                            PoemBlock(
                                coupletIndex = current.coupletIndex,
                                layoutType = VerseLayoutType.SINGLE_LINE,
                                firstText = current.text
                            )
                        )
                        i += 1
                    }
                }
                2 -> {
                    val next = sorted.getOrNull(i + 1)
                    if (next != null && next.versePosition == 3) {
                        blocks.add(
                            PoemBlock(
                                coupletIndex = current.coupletIndex,
                                layoutType = VerseLayoutType.CENTERED_PAIR,
                                firstText = current.text,
                                secondText = next.text
                            )
                        )
                        i += 2
                    } else {
                        blocks.add(
                            PoemBlock(
                                coupletIndex = current.coupletIndex,
                                layoutType = VerseLayoutType.CENTERED_PAIR,
                                firstText = current.text
                            )
                        )
                        i += 1
                    }
                }
                -1, 5 -> {
                    blocks.add(
                        PoemBlock(
                            coupletIndex = current.coupletIndex,
                            layoutType = VerseLayoutType.PROSE_PARAGRAPH,
                            firstText = current.text
                        )
                    )
                    i += 1
                }
                else -> {
                    blocks.add(
                        PoemBlock(
                            coupletIndex = current.coupletIndex,
                            layoutType = VerseLayoutType.SINGLE_LINE,
                            firstText = current.text
                        )
                    )
                    i += 1
                }
            }
        }
        return blocks
    }

    fun recitationDtosToDomain(list: List<GanjoorRecitationDto>?): List<RecitationTrack> {
        return list.orEmpty()
            .filter { !it.mp3Url.isNullOrBlank() }
            .map { r ->
                val syncMap = r.verses.orEmpty().associate { it.coupletIndex to it.audioMiliseconds }
                RecitationTrack(
                    id = r.id,
                    title = r.audioTitle?.takeIf { it.isNotBlank() } ?: "خوانش گنجور",
                    artist = r.audioArtist?.takeIf { it.isNotBlank() } ?: "خوانشگر ناشناس",
                    mp3Url = NetworkModule.resolveGanjoorUrl(r.mp3Url) ?: "",
                    sizeBytes = r.mp3SizeInBytes ?: 0L,
                    syncPoints = syncMap
                )
            }
    }

    fun commentDtosToDomain(list: List<GanjoorCommentDto>?): List<PoemComment> {
        return list.orEmpty().map { c ->
            PoemComment(
                id = c.id,
                authorName = c.authorName?.takeIf { it.isNotBlank() } ?: "کاربر گنجور",
                date = c.commentDate.orEmpty().take(10),
                text = stripHtml(c.htmlComment),
                coupletSummary = c.coupletSummary?.takeIf { it.isNotBlank() }
            )
        }.filter { it.text.isNotBlank() }
    }

    fun poemEntityToDetail(
        poem: PoemEntity,
        verses: List<VerseEntity>,
        recitations: List<RecitationTrack> = emptyList(),
        comments: List<PoemComment> = emptyList()
    ): PoemDetail {
        val blocks = if (verses.isNotEmpty()) {
            buildPoemBlocksFromEntities(verses)
        } else {
            poem.plainText.lines().filter { it.isNotBlank() }.mapIndexed { idx, line ->
                PoemBlock(
                    coupletIndex = idx,
                    layoutType = VerseLayoutType.SINGLE_LINE,
                    firstText = line.trim()
                )
            }
        }
        return PoemDetail(
            id = poem.id,
            catId = poem.catId,
            poetId = poem.poetId,
            poetName = poem.poetName,
            categoryTitle = poem.categoryTitle,
            title = poem.title,
            fullTitle = poem.fullTitle,
            fullUrl = poem.fullUrl,
            poemSummary = poem.poemSummary,
            metre = poem.metre,
            rhymeLetters = poem.rhymeLetters,
            poemFormat = poem.poemFormat,
            sourceName = poem.sourceName,
            blocks = blocks,
            plainText = poem.plainText,
            nextPoemId = poem.nextPoemId,
            nextPoemTitle = poem.nextPoemTitle,
            prevPoemId = poem.prevPoemId,
            prevPoemTitle = poem.prevPoemTitle,
            recitations = recitations,
            comments = comments,
            isDownloaded = poem.isDownloaded
        )
    }

    fun poemDtoToDetail(dto: GanjoorPoemCompleteDto, isDownloaded: Boolean = false): PoemDetail {
        val entity = poemDtoToEntity(dto, isDownloaded)
        val verseEntities = verseDtosToEntities(dto.id, dto.verses.orEmpty())
        return poemEntityToDetail(
            poem = entity,
            verses = verseEntities,
            recitations = recitationDtosToDomain(dto.recitations),
            comments = commentDtosToDomain(dto.comments)
        )
    }

    private fun extractPoetNameFromFullTitle(fullTitle: String?): String {
        if (fullTitle.isNullOrBlank()) return ""
        return fullTitle.substringBefore("»").trim()
    }
}
