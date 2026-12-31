package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface GanjoorDao {

    // --- Poets ---
    @Query("SELECT * FROM poets ORDER BY id ASC")
    fun observeAllPoets(): Flow<List<PoetEntity>>

    @Query("SELECT * FROM poets WHERE downloadedPoemCount > 0 ORDER BY downloadedPoemCount DESC, name ASC")
    fun observeDownloadedPoets(): Flow<List<PoetEntity>>

    @Query("SELECT * FROM poets WHERE id = :poetId")
    suspend fun getPoetById(poetId: Int): PoetEntity?

    @Query("SELECT * FROM poets")
    suspend fun getAllPoetsOnce(): List<PoetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPoets(poets: List<PoetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPoet(poet: PoetEntity)

    @Query("UPDATE poets SET downloadStatus = :status, downloadedPoemCount = :count, lastUpdatedMillis = :updatedAt WHERE id = :poetId")
    suspend fun updatePoetDownloadStats(poetId: Int, status: String, count: Int, updatedAt: Long = System.currentTimeMillis())

    @Query(
        """
        UPDATE poets SET
            downloadStatus = :status,
            downloadedPoemCount = :count,
            installedPubDate = :installedPubDate,
            localAvatarPath = COALESCE(:localAvatarPath, localAvatarPath),
            description = COALESCE(:description, description),
            lastUpdatedMillis = :updatedAt
        WHERE id = :poetId
        """
    )
    suspend fun updatePoetAfterGdbImport(
        poetId: Int,
        status: String,
        count: Int,
        installedPubDate: String?,
        localAvatarPath: String?,
        description: String?,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query(
        """
        UPDATE poets SET
            gdbDownloadUrl = :downloadUrl,
            gdbSizeBytes = :sizeBytes,
            remotePubDate = :pubDate,
            imageUrl = COALESCE(:imageUrl, imageUrl),
            rootCatId = CASE WHEN rootCatId = 0 THEN :catId ELSE rootCatId END
        WHERE id = :poetId
        """
    )
    suspend fun updatePoetGdbMeta(
        poetId: Int,
        catId: Int,
        downloadUrl: String,
        sizeBytes: Long,
        pubDate: String?,
        imageUrl: String?
    )

    @Query("UPDATE poets SET localAvatarPath = :path WHERE id = :poetId")
    suspend fun updatePoetLocalAvatar(poetId: Int, path: String)

    // --- Categories ---
    @Query("SELECT * FROM categories WHERE id = :catId")
    suspend fun getCategoryById(catId: Int): CategoryEntity?

    @Query("SELECT * FROM categories WHERE parentId = :parentId ORDER BY sortOrder ASC, id ASC")
    suspend fun getChildCategories(parentId: Int): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE poetId = :poetId ORDER BY sortOrder ASC, id ASC")
    fun observeCategoriesByPoet(poetId: Int): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity)

    @Query("UPDATE categories SET isDownloaded = :downloaded WHERE id = :catId")
    suspend fun markCategoryDownloaded(catId: Int, downloaded: Boolean)

    // --- Poems & Verses ---
    @Query("SELECT * FROM poems WHERE id = :poemId")
    suspend fun getPoemById(poemId: Int): PoemEntity?

    @Query("SELECT * FROM poems WHERE catId = :catId ORDER BY id ASC")
    suspend fun getPoemsInCategory(catId: Int): List<PoemEntity>

    @Query("SELECT * FROM verses WHERE poemId = :poemId ORDER BY vOrder ASC")
    suspend fun getVersesForPoem(poemId: Int): List<VerseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPoem(poem: PoemEntity)

    @Query("DELETE FROM verses WHERE poemId = :poemId")
    suspend fun deleteVersesForPoem(poemId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<VerseEntity>)

    @Transaction
    suspend fun saveFullPoemWithVerses(poem: PoemEntity, verses: List<VerseEntity>) {
        upsertPoem(poem)
        deleteVersesForPoem(poem.id)
        if (verses.isNotEmpty()) {
            insertVerses(verses)
        }
    }

    @Query("SELECT COUNT(*) FROM poems WHERE poetId = :poetId AND isDownloaded = 1")
    suspend fun countDownloadedPoemsForPoet(poetId: Int): Int

    @Query("SELECT COUNT(*) FROM poems WHERE isDownloaded = 1")
    fun observeTotalDownloadedPoemCount(): Flow<Int>

    @Query("SELECT * FROM poems WHERE poetId = :poetId AND isDownloaded = 1 ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomDownloadedPoemForPoet(poetId: Int): PoemEntity?

    @Query("SELECT * FROM poems WHERE isDownloaded = 1 ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomDownloadedPoem(): PoemEntity?

    // --- Offline Search ---
    @Query(
        """
        SELECT DISTINCT p.* FROM poems p
        LEFT JOIN verses v ON p.id = v.poemId
        WHERE p.isDownloaded = 1
          AND (:poetId = 0 OR p.poetId = :poetId)
          AND (:catId = 0 OR p.catId = :catId)
          AND (p.title LIKE '%' || :query || '%' OR p.plainText LIKE '%' || :query || '%' OR v.text LIKE '%' || :query || '%')
        ORDER BY p.id ASC
        LIMIT 60
        """
    )
    suspend fun searchOfflinePoems(query: String, poetId: Int = 0, catId: Int = 0): List<PoemEntity>

    // --- Delete Offline Data ---
    @Query("DELETE FROM poems WHERE poetId = :poetId AND isDownloaded = 1")
    suspend fun deleteDownloadedPoemsForPoet(poetId: Int)

    @Query("DELETE FROM poems WHERE catId = :catId AND isDownloaded = 1")
    suspend fun deleteDownloadedPoemsForCategory(catId: Int)

    @Query("UPDATE categories SET isDownloaded = 0 WHERE poetId = :poetId")
    suspend fun clearCategoryDownloadsForPoet(poetId: Int)

    @Transaction
    suspend fun removePoetDownloads(poetId: Int) {
        deleteDownloadedPoemsForPoet(poetId)
        clearCategoryDownloadsForPoet(poetId)
        updatePoetAfterGdbImport(
            poetId = poetId,
            status = "NONE",
            count = 0,
            installedPubDate = null,
            localAvatarPath = null,
            description = null
        )
    }

    @Query("UPDATE poets SET installedPubDate = NULL WHERE id = :poetId")
    suspend fun clearInstalledPubDate(poetId: Int)

    // --- Favorites & Notes ---
    @Query("SELECT * FROM favorites ORDER BY addedAtMillis DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE poemId = :poemId)")
    fun observeIsFavorite(poemId: Int): Flow<Boolean>

    @Query("SELECT * FROM favorites WHERE poemId = :poemId")
    fun observeFavorite(poemId: Int): Flow<FavoriteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(favorite: FavoriteEntity)

    @Query("UPDATE favorites SET personalNote = :note WHERE poemId = :poemId")
    suspend fun updateFavoriteNote(poemId: Int, note: String)

    @Query("DELETE FROM favorites WHERE poemId = :poemId")
    suspend fun deleteFavorite(poemId: Int)

    // --- Faal History ---
    @Query("SELECT * FROM faal_history ORDER BY takenAtMillis DESC LIMIT 30")
    fun observeFaalHistory(): Flow<List<FaalHistoryEntity>>

    @Insert
    suspend fun insertFaalHistory(entry: FaalHistoryEntity)
}
