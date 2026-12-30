package com.example.data.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GanjoorPoetDto(
    val id: Int = 0,
    val name: String = "",
    val nickname: String? = null,
    val description: String? = null,
    val fullUrl: String? = null,
    val imageUrl: String? = null,
    val rootCatId: Int = 0,
    val birthYearInLHijri: Int? = null,
    val deathYearInLHijri: Int? = null,
    val birthPlace: String? = null,
    val published: Boolean? = true
)

@JsonClass(generateAdapter = true)
data class GanjoorCatSummaryDto(
    val id: Int = 0,
    val title: String = "",
    val urlSlug: String? = null,
    val fullUrl: String? = null,
    val description: String? = null
)

@JsonClass(generateAdapter = true)
data class GanjoorCatDto(
    val id: Int = 0,
    val title: String = "",
    val urlSlug: String? = null,
    val fullUrl: String? = null,
    val description: String? = null,
    val ancestors: List<GanjoorCatSummaryDto>? = emptyList(),
    val children: List<GanjoorCatSummaryDto>? = emptyList(),
    val poems: List<GanjoorPoemSummaryDto>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class GanjoorPoetCompleteDto(
    val poet: GanjoorPoetDto? = null,
    val cat: GanjoorCatDto? = null
)

@JsonClass(generateAdapter = true)
data class GanjoorPoemSummaryDto(
    val id: Int = 0,
    val title: String = "",
    val urlSlug: String? = null,
    val fullUrl: String? = null,
    val plainText: String? = null,
    val excerpt: String? = null
)

@JsonClass(generateAdapter = true)
data class GanjoorVerseDto(
    val id: Int = 0,
    val vOrder: Int = 0,
    val coupletIndex: Int = 0,
    val versePosition: Int = 0,
    val text: String = "",
    val sectionIndex: Int? = 0
)

@JsonClass(generateAdapter = true)
data class GanjoorMetreDto(
    val id: Int = 0,
    val rhythm: String? = null,
    val name: String? = null,
    val verseCount: Int? = null
)

@JsonClass(generateAdapter = true)
data class GanjoorPoemSectionDto(
    val index: Int = 0,
    val poemId: Int = 0,
    val poemFormat: String? = null,
    val rhymeLetters: String? = null,
    val ganjoorMetre: GanjoorMetreDto? = null
)

@JsonClass(generateAdapter = true)
data class GanjoorRecitationSyncDto(
    val coupletIndex: Int = 0,
    val audioMiliseconds: Long = 0L,
    val verseOrder: Int? = null
)

@JsonClass(generateAdapter = true)
data class GanjoorRecitationDto(
    val id: Int = 0,
    val audioTitle: String? = null,
    val audioArtist: String? = null,
    val audioArtistUrl: String? = null,
    val audioSrc: String? = null,
    val mp3Url: String? = null,
    val mp3SizeInBytes: Long? = null,
    val verses: List<GanjoorRecitationSyncDto>? = null
)

@JsonClass(generateAdapter = true)
data class GanjoorCommentDto(
    val id: Int = 0,
    val authorName: String? = null,
    val commentDate: String? = null,
    val htmlComment: String? = null,
    val coupletIndex: Int? = null,
    val coupletSummary: String? = null
)

@JsonClass(generateAdapter = true)
data class GanjoorPoemCompleteDto(
    val id: Int = 0,
    val title: String = "",
    val fullTitle: String? = null,
    val urlSlug: String? = null,
    val fullUrl: String? = null,
    val plainText: String? = null,
    val htmlText: String? = null,
    val poemSummary: String? = null,
    val sourceName: String? = null,
    val category: GanjoorPoetCompleteDto? = null,
    val verses: List<GanjoorVerseDto>? = emptyList(),
    val sections: List<GanjoorPoemSectionDto>? = emptyList(),
    val next: GanjoorPoemSummaryDto? = null,
    val previous: GanjoorPoemSummaryDto? = null,
    val recitations: List<GanjoorRecitationDto>? = emptyList(),
    val comments: List<GanjoorCommentDto>? = emptyList()
)
