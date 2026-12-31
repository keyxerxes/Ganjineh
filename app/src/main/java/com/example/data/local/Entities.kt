package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "poets")
data class PoetEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val nickname: String?,
    val description: String?,
    val fullUrl: String?,
    val imageUrl: String?,
    val rootCatId: Int,
    val birthYearLHijri: Int?,
    val deathYearLHijri: Int?,
    val downloadStatus: String = "NONE", // NONE, PARTIAL, COMPLETE
    val downloadedPoemCount: Int = 0,
    val lastUpdatedMillis: Long = System.currentTimeMillis(),
    val gdbDownloadUrl: String? = null,
    val gdbSizeBytes: Long = 0L,
    val remotePubDate: String? = null,
    val installedPubDate: String? = null,
    val localAvatarPath: String? = null
)

@Entity(
    tableName = "categories",
    indices = [Index("poetId"), Index("parentId")]
)
data class CategoryEntity(
    @PrimaryKey val id: Int,
    val poetId: Int,
    val parentId: Int?,
    val title: String,
    val fullUrl: String?,
    val description: String?,
    val ancestorsSerialized: String = "", // format: id::title||id::title
    val isDownloaded: Boolean = false,
    val poemCount: Int = 0,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "poems",
    indices = [Index("catId"), Index("poetId"), Index("isDownloaded")]
)
data class PoemEntity(
    @PrimaryKey val id: Int,
    val catId: Int,
    val poetId: Int,
    val poetName: String,
    val categoryTitle: String,
    val title: String,
    val fullTitle: String,
    val fullUrl: String?,
    val plainText: String,
    val poemSummary: String?,
    val metre: String?,
    val rhymeLetters: String?,
    val poemFormat: String?,
    val sourceName: String?,
    val nextPoemId: Int?,
    val nextPoemTitle: String?,
    val prevPoemId: Int?,
    val prevPoemTitle: String?,
    val isDownloaded: Boolean = false,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "verses",
    foreignKeys = [
        ForeignKey(
            entity = PoemEntity::class,
            parentColumns = ["id"],
            childColumns = ["poemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("poemId")]
)
data class VerseEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0L,
    val remoteId: Int,
    val poemId: Int,
    val vOrder: Int,
    val coupletIndex: Int,
    val versePosition: Int,
    val text: String
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val poemId: Int,
    val poetId: Int,
    val poemTitle: String,
    val poetName: String,
    val categoryTitle: String,
    val firstCouplet: String,
    val personalNote: String = "",
    val addedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "faal_history")
data class FaalHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val poemId: Int,
    val poemTitle: String,
    val firstCouplet: String,
    val intention: String = "",
    val takenAtMillis: Long = System.currentTimeMillis()
)
