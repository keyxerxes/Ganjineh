package com.example.domain.model

enum class DownloadStatus {
    NONE,
    PARTIAL,
    COMPLETE;

    companion object {
        fun fromString(value: String?): DownloadStatus =
            entries.firstOrNull { it.name == value } ?: NONE
    }
}

enum class PoetFilterTab(val labelFa: String) {
    ALL("همه شاعران"),
    FEATURED("برگزیدگان"),
    COMPACT("کم‌حجم (< ۱ MB)"),
    OFFLINE("آفلاین"),
    UPDATES("آپدیت موجود")
}

data class Poet(
    val id: Int,
    val name: String,
    val nickname: String?,
    val description: String?,
    val fullUrl: String?,
    val imageUrl: String?,
    val rootCatId: Int,
    val birthYearLHijri: Int?,
    val deathYearLHijri: Int?,
    val downloadStatus: DownloadStatus,
    val downloadedPoemCount: Int,
    val gdbDownloadUrl: String? = null,
    val gdbSizeBytes: Long = 0L,
    val remotePubDate: String? = null,
    val installedPubDate: String? = null,
    val localAvatarPath: String? = null
) {
    val hasPoemUpdate: Boolean
        get() = !installedPubDate.isNullOrBlank() &&
            !remotePubDate.isNullOrBlank() &&
            remotePubDate > installedPubDate

    val preferredAvatarModel: String?
        get() = localAvatarPath?.takeIf { it.isNotBlank() } ?: imageUrl

    val hasFastPackage: Boolean
        get() = !gdbDownloadUrl.isNullOrBlank()
}

data class BreadcrumbItem(
    val id: Int,
    val title: String,
    val isPoetRoot: Boolean = false
)

data class CategorySummary(
    val id: Int,
    val title: String,
    val fullUrl: String?,
    val description: String?,
    val isDownloaded: Boolean = false
)

data class PoemSummary(
    val id: Int,
    val title: String,
    val fullUrl: String?,
    val excerpt: String?,
    val isDownloaded: Boolean = false
)

data class CategoryPage(
    val poet: Poet?,
    val categoryId: Int,
    val title: String,
    val description: String?,
    val breadcrumbs: List<BreadcrumbItem>,
    val subCategories: List<CategorySummary>,
    val poems: List<PoemSummary>,
    val isDownloaded: Boolean,
    val isFromCache: Boolean
)

enum class VerseLayoutType {
    HEMIS_PAIR,      // Right + Left (classic bayt)
    CENTERED_PAIR,   // Centered verse 1 + 2 (tarjee-band / tarkib-band)
    SINGLE_LINE,     // Single hemistich / Nimaic free verse
    PROSE_PARAGRAPH  // Prose / Golestan / footnote
}

data class PoemBlock(
    val coupletIndex: Int,
    val layoutType: VerseLayoutType,
    val firstText: String,
    val secondText: String? = null
)

data class RecitationTrack(
    val id: Int,
    val title: String,
    val artist: String,
    val mp3Url: String,
    val sizeBytes: Long,
    val syncPoints: Map<Int, Long> = emptyMap() // coupletIndex -> millis
)

data class PoemComment(
    val id: Int,
    val authorName: String,
    val date: String,
    val text: String,
    val coupletSummary: String?
)

data class PoemDetail(
    val id: Int,
    val catId: Int,
    val poetId: Int,
    val poetName: String,
    val categoryTitle: String,
    val title: String,
    val fullTitle: String,
    val fullUrl: String?,
    val poemSummary: String?,
    val metre: String?,
    val rhymeLetters: String?,
    val poemFormat: String?,
    val sourceName: String?,
    val blocks: List<PoemBlock>,
    val plainText: String,
    val nextPoemId: Int?,
    val nextPoemTitle: String?,
    val prevPoemId: Int?,
    val prevPoemTitle: String?,
    val recitations: List<RecitationTrack>,
    val comments: List<PoemComment>,
    val isDownloaded: Boolean
)

data class DownloadTaskProgress(
    val targetKey: String, // "poet_1" or "cat_24"
    val title: String,
    val poetId: Int,
    val catId: Int?,
    val completedPoems: Int,
    val totalPoems: Int,
    val currentPoemTitle: String = "",
    val isFinished: Boolean = false,
    val errorMessage: String? = null,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val isPackageMode: Boolean = false
)

enum class SearchMode(val labelFa: String) {
    AUTO("خودکار"),
    ONLINE("آنلاین (کل گنجور)"),
    OFFLINE("آفلاین (ذخیره‌شده)")
}

data class SearchResultItem(
    val poemId: Int,
    val title: String,
    val fullTitle: String,
    val poetName: String,
    val excerpt: String,
    val isOfflineAvailable: Boolean
)
