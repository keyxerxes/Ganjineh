package com.example.data.repository

import android.content.Context
import coil.Coil
import coil.request.ImageRequest
import com.example.data.download.GdbCatalogEntry
import com.example.data.download.GdbCatalogParser
import com.example.data.local.FaalHistoryEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.GanjoorDao
import com.example.data.local.PoetEntity
import com.example.data.remote.GanjoorApiService
import com.example.domain.model.BreadcrumbItem
import com.example.domain.model.CategoryPage
import com.example.domain.model.CategorySummary
import com.example.domain.model.PoemComment
import com.example.domain.model.PoemDetail
import com.example.domain.model.PoemSummary
import com.example.domain.model.Poet
import com.example.domain.model.SearchMode
import com.example.domain.model.SearchResultItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class GanjoorRepository(
    private val appContext: Context,
    private val api: GanjoorApiService,
    private val dao: GanjoorDao
) {
    fun observePoets(): Flow<List<Poet>> =
        dao.observeAllPoets().map { list -> list.map(GanjoorMapper::poetEntityToDomain) }

    fun observeDownloadedPoets(): Flow<List<Poet>> =
        dao.observeDownloadedPoets().map { list -> list.map(GanjoorMapper::poetEntityToDomain) }

    fun observeTotalDownloadedPoems(): Flow<Int> = dao.observeTotalDownloadedPoemCount()

    fun observeFavorites(): Flow<List<FavoriteEntity>> = dao.observeFavorites()

    fun observeIsFavorite(poemId: Int): Flow<Boolean> = dao.observeIsFavorite(poemId)

    fun observeFavorite(poemId: Int): Flow<FavoriteEntity?> = dao.observeFavorite(poemId)

    fun observeFaalHistory(): Flow<List<FaalHistoryEntity>> = dao.observeFaalHistory()

    suspend fun refreshPoets(): Result<List<Poet>> = withContext(Dispatchers.IO) {
        runCatching {
            val (remotePoetsResult, catalogResult) = coroutineScope {
                val apiDeferred = async { runCatching { api.getPoets().filter { it.published != false } } }
                val gdbDeferred = async { GdbCatalogParser.fetchCatalog() }
                apiDeferred.await() to gdbDeferred.await()
            }

            val existingMap = dao.getAllPoetsOnce().associateBy { it.id }
            val catalogByPoet: Map<Int, GdbCatalogEntry> = catalogResult.getOrNull()
                ?.associateBy { it.poetId }
                .orEmpty()

            val remotePoets = remotePoetsResult.getOrNull()
            val mergedEntities = LinkedHashMap<Int, PoetEntity>()

            if (remotePoets != null) {
                remotePoets.forEach { dto ->
                    val existing = existingMap[dto.id]
                    val gdb = catalogByPoet[dto.id]
                    val entity = GanjoorMapper.poetDtoToEntity(dto, existing).let { base ->
                        if (gdb != null) {
                            base.copy(
                                gdbDownloadUrl = gdb.downloadUrl,
                                gdbSizeBytes = gdb.fileSizeBytes,
                                remotePubDate = gdb.pubDate ?: base.remotePubDate,
                                imageUrl = base.imageUrl ?: gdb.imageUrl,
                                rootCatId = if (base.rootCatId != 0) base.rootCatId else gdb.catId
                            )
                        } else {
                            base
                        }
                    }
                    mergedEntities[entity.id] = entity
                }
            } else if (catalogByPoet.isEmpty()) {
                // Both API and GDB catalog failed
                throw remotePoetsResult.exceptionOrNull()
                    ?: catalogResult.exceptionOrNull()
                    ?: IllegalStateException("خطا در اتصال به گنجور")
            }

            // Also include poets available in the official GDB catalog (even if API was unavailable)
            catalogByPoet.values.forEach { gdb ->
                val current = mergedEntities[gdb.poetId] ?: existingMap[gdb.poetId]
                if (current != null) {
                    mergedEntities[gdb.poetId] = current.copy(
                        gdbDownloadUrl = gdb.downloadUrl,
                        gdbSizeBytes = gdb.fileSizeBytes,
                        remotePubDate = gdb.pubDate ?: current.remotePubDate,
                        imageUrl = current.imageUrl ?: gdb.imageUrl,
                        rootCatId = if (current.rootCatId != 0) current.rootCatId else gdb.catId
                    )
                } else {
                    mergedEntities[gdb.poetId] = PoetEntity(
                        id = gdb.poetId,
                        name = gdb.catName.ifBlank { "شاعر ${gdb.poetId}" },
                        nickname = null,
                        description = null,
                        fullUrl = null,
                        imageUrl = gdb.imageUrl,
                        rootCatId = gdb.catId,
                        birthYearLHijri = null,
                        deathYearLHijri = null,
                        gdbDownloadUrl = gdb.downloadUrl,
                        gdbSizeBytes = gdb.fileSizeBytes,
                        remotePubDate = gdb.pubDate
                    )
                }
            }

            val finalList = mergedEntities.values.toList()
            if (finalList.isNotEmpty()) {
                dao.upsertPoets(finalList)
                prefetchTopPoetAvatars(finalList)
            }
            finalList.map(GanjoorMapper::poetEntityToDomain)
        }
    }

    /**
     * Lightweight check strictly against androidgdbs.xml to detect edited/updated poems
     * for already-downloaded poets. Returns the count of poets with updates available.
     */
    suspend fun refreshGdbCatalogOnly(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val catalog = GdbCatalogParser.fetchCatalog().getOrThrow()
            val catalogMap = catalog.associateBy { it.poetId }
            val localPoets = dao.getAllPoetsOnce()
            var updatesCount = 0

            catalog.forEach { entry ->
                dao.updatePoetGdbMeta(
                    poetId = entry.poetId,
                    catId = entry.catId,
                    downloadUrl = entry.downloadUrl,
                    sizeBytes = entry.fileSizeBytes,
                    pubDate = entry.pubDate,
                    imageUrl = entry.imageUrl
                )
            }

            localPoets.forEach { local ->
                val remote = catalogMap[local.id] ?: return@forEach
                val installed = local.installedPubDate
                val pub = remote.pubDate
                if (!installed.isNullOrBlank() && !pub.isNullOrBlank() && pub > installed) {
                    updatesCount++
                }
            }
            updatesCount
        }
    }

    private fun prefetchTopPoetAvatars(poets: List<PoetEntity>) {
        val loader = Coil.imageLoader(appContext)
        val priorityIds = setOf(2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 28, 30, 31, 35, 39, 41, 43, 50)
        val targets = poets
            .filter { it.localAvatarPath.isNullOrBlank() && !it.imageUrl.isNullOrBlank() }
            .sortedByDescending { if (it.id in priorityIds) 1 else 0 }
            .take(36)

        targets.forEach { poet ->
            val url = poet.imageUrl ?: return@forEach
            val request = ImageRequest.Builder(appContext)
                .data(url)
                .build()
            loader.enqueue(request)
        }
    }

    suspend fun loadPoetCategory(poetId: Int): Result<CategoryPage> = withContext(Dispatchers.IO) {
        val localPoet = dao.getPoetById(poetId)
        val onlineAttempt = runCatching {
            val response = api.getPoetById(poetId)
            val poetDto = response.poet
            val catDto = response.cat ?: error("دسته‌بندی شاعر یافت نشد")

            if (poetDto != null) {
                dao.upsertPoet(GanjoorMapper.poetDtoToEntity(poetDto, localPoet))
            }
            val existingCat = dao.getCategoryById(catDto.id)
            dao.upsertCategory(
                GanjoorMapper.catDtoToEntity(
                    cat = catDto,
                    poetId = poetDto?.id ?: poetId,
                    parentId = null,
                    isDownloaded = existingCat?.isDownloaded ?: false
                )
            )
            buildCategoryPageFromApi(
                poet = poetDto?.let { GanjoorMapper.poetDtoToDomain(it, localPoet) }
                    ?: localPoet?.let(GanjoorMapper::poetEntityToDomain),
                cat = catDto,
                isCatDownloaded = existingCat?.isDownloaded ?: false
            )
        }

        if (onlineAttempt.isSuccess) return@withContext onlineAttempt

        // Offline fallback from Room
        if (localPoet != null) {
            val localPage = loadCategoryFromRoom(localPoet.rootCatId, localPoet)
            if (localPage != null) {
                return@withContext Result.success(localPage)
            }
        }
        onlineAttempt
    }

    suspend fun loadCategory(catId: Int, poetIdHint: Int? = null): Result<CategoryPage> = withContext(Dispatchers.IO) {
        val existingCat = dao.getCategoryById(catId)
        val localPoet = (existingCat?.poetId ?: poetIdHint)?.let { dao.getPoetById(it) }

        val onlineAttempt = runCatching {
            val response = api.getCategoryById(catId, poems = true)
            val poetDto = response.poet
            val catDto = response.cat ?: error("بخش مورد نظر یافت نشد")
            val resolvedPoetId = poetDto?.id ?: existingCat?.poetId ?: poetIdHint ?: 0

            val currentLocalPoet = if (poetDto != null) {
                val merged = GanjoorMapper.poetDtoToEntity(poetDto, localPoet)
                dao.upsertPoet(merged)
                merged
            } else {
                localPoet
            }

            val parentId = catDto.ancestors?.lastOrNull()?.id
            dao.upsertCategory(
                GanjoorMapper.catDtoToEntity(
                    cat = catDto,
                    poetId = resolvedPoetId,
                    parentId = parentId,
                    isDownloaded = existingCat?.isDownloaded ?: false
                )
            )

            buildCategoryPageFromApi(
                poet = currentLocalPoet?.let(GanjoorMapper::poetEntityToDomain),
                cat = catDto,
                isCatDownloaded = existingCat?.isDownloaded ?: false
            )
        }

        if (onlineAttempt.isSuccess) return@withContext onlineAttempt

        val roomPage = loadCategoryFromRoom(catId, localPoet)
        if (roomPage != null) {
            return@withContext Result.success(roomPage)
        }
        onlineAttempt
    }

    private suspend fun buildCategoryPageFromApi(
        poet: Poet?,
        cat: com.example.data.remote.GanjoorCatDto,
        isCatDownloaded: Boolean
    ): CategoryPage {
        val resolvedPoetId = poet?.id ?: 0
        val children = cat.children.orEmpty().mapIndexed { index, child ->
            val existingChild = dao.getCategoryById(child.id)
            if (existingChild == null && resolvedPoetId != 0) {
                dao.upsertCategory(
                    com.example.data.local.CategoryEntity(
                        id = child.id,
                        poetId = resolvedPoetId,
                        parentId = cat.id,
                        title = child.title,
                        fullUrl = child.fullUrl,
                        description = child.description,
                        isDownloaded = false,
                        sortOrder = index
                    )
                )
            }
            CategorySummary(
                id = child.id,
                title = child.title,
                fullUrl = child.fullUrl,
                description = child.description,
                isDownloaded = existingChild?.isDownloaded ?: false
            )
        }

        val downloadedPoemIds = dao.getPoemsInCategory(cat.id)
            .filter { it.isDownloaded }
            .map { it.id }
            .toSet()

        val poems = cat.poems.orEmpty().map { p ->
            PoemSummary(
                id = p.id,
                title = p.title,
                fullUrl = p.fullUrl,
                excerpt = p.excerpt ?: p.plainText?.lineSequence()?.firstOrNull(),
                isDownloaded = downloadedPoemIds.contains(p.id)
            )
        }

        val breadcrumbs = cat.ancestors.orEmpty().map {
            BreadcrumbItem(id = it.id, title = it.title, isPoetRoot = it.id == poet?.rootCatId)
        } + BreadcrumbItem(id = cat.id, title = cat.title, isPoetRoot = cat.id == poet?.rootCatId)

        return CategoryPage(
            poet = poet,
            categoryId = cat.id,
            title = cat.title,
            description = cat.description,
            breadcrumbs = breadcrumbs,
            subCategories = children,
            poems = poems,
            isDownloaded = isCatDownloaded,
            isFromCache = false
        )
    }

    private suspend fun loadCategoryFromRoom(catId: Int, localPoet: PoetEntity?): CategoryPage? {
        val catEntity = dao.getCategoryById(catId) ?: return null
        val poet = localPoet ?: dao.getPoetById(catEntity.poetId)
        val children = dao.getChildCategories(catId).map {
            CategorySummary(
                id = it.id,
                title = it.title,
                fullUrl = it.fullUrl,
                description = it.description,
                isDownloaded = it.isDownloaded
            )
        }
        val poems = dao.getPoemsInCategory(catId).map {
            PoemSummary(
                id = it.id,
                title = it.title,
                fullUrl = it.fullUrl,
                excerpt = it.plainText.lineSequence().firstOrNull(),
                isDownloaded = it.isDownloaded
            )
        }
        val breadcrumbs = GanjoorMapper.deserializeBreadcrumbs(catEntity.ancestorsSerialized) +
            BreadcrumbItem(id = catEntity.id, title = catEntity.title, isPoetRoot = catEntity.id == poet?.rootCatId)

        return CategoryPage(
            poet = poet?.let(GanjoorMapper::poetEntityToDomain),
            categoryId = catEntity.id,
            title = catEntity.title,
            description = catEntity.description,
            breadcrumbs = breadcrumbs,
            subCategories = children,
            poems = poems,
            isDownloaded = catEntity.isDownloaded,
            isFromCache = true
        )
    }

    suspend fun loadPoem(poemId: Int): Result<PoemDetail> = withContext(Dispatchers.IO) {
        val localPoem = dao.getPoemById(poemId)
        val localVerses = if (localPoem != null) dao.getVersesForPoem(poemId) else emptyList()

        if (localPoem != null && localPoem.isDownloaded && localVerses.isNotEmpty()) {
            // Immediate offline display; also try fetching recitations/comments lightly if online
            val baseDetail = GanjoorMapper.poemEntityToDetail(localPoem, localVerses)
            val remoteExtras = runCatching { api.getPoemById(poemId) }.getOrNull()
            return@withContext Result.success(
                if (remoteExtras != null) {
                    baseDetail.copy(
                        recitations = GanjoorMapper.recitationDtosToDomain(remoteExtras.recitations),
                        comments = GanjoorMapper.commentDtosToDomain(remoteExtras.comments)
                    )
                } else {
                    baseDetail
                }
            )
        }

        val remoteResult = runCatching {
            val dto = api.getPoemById(poemId)
            GanjoorMapper.poemDtoToDetail(dto, isDownloaded = localPoem?.isDownloaded ?: false)
        }
        if (remoteResult.isSuccess) return@withContext remoteResult

        if (localPoem != null && localVerses.isNotEmpty()) {
            return@withContext Result.success(GanjoorMapper.poemEntityToDetail(localPoem, localVerses))
        }
        remoteResult
    }

    suspend fun loadMoreComments(poemId: Int): Result<List<PoemComment>> = withContext(Dispatchers.IO) {
        runCatching {
            GanjoorMapper.commentDtosToDomain(api.getPoemComments(poemId))
        }
    }

    suspend fun loadSimilarPoems(metre: String, rhyme: String): Result<List<SearchResultItem>> = withContext(Dispatchers.IO) {
        runCatching {
            api.getSimilarPoems(metre = metre, rhyme = rhyme, pageNumber = 1, pageSize = 15)
                .map { dto ->
                    val firstVerse = dto.verses?.firstOrNull()?.text ?: dto.plainText?.lineSequence()?.firstOrNull().orEmpty()
                    SearchResultItem(
                        poemId = dto.id,
                        title = dto.title,
                        fullTitle = dto.fullTitle ?: dto.title,
                        poetName = dto.category?.poet?.name ?: "",
                        excerpt = firstVerse,
                        isOfflineAvailable = dao.getPoemById(dto.id)?.isDownloaded == true
                    )
                }
        }
    }

    suspend fun takeHafezFaal(intention: String = ""): Result<Pair<PoemDetail, Boolean>> = withContext(Dispatchers.IO) {
        val online = runCatching {
            val dto = api.getHafezFaal()
            val isOffline = dao.getPoemById(dto.id)?.isDownloaded == true
            val detail = GanjoorMapper.poemDtoToDetail(dto, isOffline)
            recordFaal(detail, intention)
            detail to false // false = online
        }
        if (online.isSuccess) return@withContext online

        // Offline fallback: find Hafez in local DB (Ganjoor Hafez id is 2, also match name)
        val hafez = dao.getPoetById(2)
        val offlinePoem = if (hafez != null) {
            dao.getRandomDownloadedPoemForPoet(hafez.id)
        } else {
            dao.getRandomDownloadedPoem()
        }

        if (offlinePoem != null) {
            val verses = dao.getVersesForPoem(offlinePoem.id)
            val detail = GanjoorMapper.poemEntityToDetail(offlinePoem, verses)
            recordFaal(detail, intention)
            return@withContext Result.success(detail to true) // true = offline fallback
        }

        Result.failure(online.exceptionOrNull() ?: IllegalStateException("برای فال آفلاین ابتدا اشعار حافظ را دانلود کنید"))
    }

    suspend fun takeRandomPoem(poetId: Int = 0): Result<Pair<PoemDetail, Boolean>> = withContext(Dispatchers.IO) {
        val online = runCatching {
            val dto = api.getRandomPoem(poetId)
            val isOffline = dao.getPoemById(dto.id)?.isDownloaded == true
            GanjoorMapper.poemDtoToDetail(dto, isOffline) to false
        }
        if (online.isSuccess) return@withContext online

        val offlinePoem = if (poetId != 0) {
            dao.getRandomDownloadedPoemForPoet(poetId)
        } else {
            dao.getRandomDownloadedPoem()
        }
        if (offlinePoem != null) {
            val verses = dao.getVersesForPoem(offlinePoem.id)
            return@withContext Result.success(GanjoorMapper.poemEntityToDetail(offlinePoem, verses) to true)
        }
        Result.failure(online.exceptionOrNull() ?: IllegalStateException("شعری برای نمایش آفلاین یافت نشد"))
    }

    private suspend fun recordFaal(detail: PoemDetail, intention: String) {
        val firstCouplet = detail.blocks.firstOrNull()?.let { block ->
            if (block.secondText != null) "${block.firstText} / ${block.secondText}" else block.firstText
        } ?: detail.title
        dao.insertFaalHistory(
            FaalHistoryEntity(
                poemId = detail.id,
                poemTitle = detail.title,
                firstCouplet = firstCouplet,
                intention = intention
            )
        )
    }

    suspend fun searchPoems(
        query: String,
        poetId: Int = 0,
        catId: Int = 0,
        mode: SearchMode = SearchMode.AUTO,
        page: Int = 1
    ): Result<Pair<List<SearchResultItem>, Boolean>> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return@withContext Result.success(emptyList<SearchResultItem>() to false)

        if (mode == SearchMode.OFFLINE) {
            val local = searchOfflineOnly(cleanQuery, poetId, catId)
            return@withContext Result.success(local to true)
        }

        val onlineResult = runCatching {
            val list = api.searchPoems(
                term = cleanQuery,
                poetId = poetId,
                catId = catId,
                pageNumber = page,
                pageSize = 25
            )
            list.map { dto ->
                val snippet = dto.verses?.firstOrNull { it.text.contains(cleanQuery) }?.text
                    ?: dto.verses?.firstOrNull()?.text
                    ?: dto.plainText?.lines()?.firstOrNull { it.contains(cleanQuery) }
                    ?: dto.plainText?.lineSequence()?.firstOrNull().orEmpty()
                SearchResultItem(
                    poemId = dto.id,
                    title = dto.title,
                    fullTitle = dto.fullTitle ?: dto.title,
                    poetName = dto.category?.poet?.name ?: dto.fullTitle?.substringBefore("»")?.trim().orEmpty(),
                    excerpt = snippet,
                    isOfflineAvailable = dao.getPoemById(dto.id)?.isDownloaded == true
                )
            } to false
        }

        if (onlineResult.isSuccess || mode == SearchMode.ONLINE) {
            return@withContext onlineResult
        }

        // AUTO fallback to offline
        val local = searchOfflineOnly(cleanQuery, poetId, catId)
        Result.success(local to true)
    }

    private suspend fun searchOfflineOnly(query: String, poetId: Int, catId: Int): List<SearchResultItem> {
        return dao.searchOfflinePoems(query, poetId, catId).map { poem ->
            val matchedLine = poem.plainText.lines().firstOrNull { it.contains(query) }
                ?: poem.plainText.lineSequence().firstOrNull().orEmpty()
            SearchResultItem(
                poemId = poem.id,
                title = poem.title,
                fullTitle = poem.fullTitle,
                poetName = poem.poetName,
                excerpt = matchedLine,
                isOfflineAvailable = true
            )
        }
    }

    suspend fun toggleFavorite(poem: PoemDetail, currentlyFavorite: Boolean) = withContext(Dispatchers.IO) {
        if (currentlyFavorite) {
            dao.deleteFavorite(poem.id)
        } else {
            val firstCouplet = poem.blocks.firstOrNull()?.let { b ->
                if (b.secondText != null) "${b.firstText}\n${b.secondText}" else b.firstText
            } ?: poem.title
            dao.upsertFavorite(
                FavoriteEntity(
                    poemId = poem.id,
                    poetId = poem.poetId,
                    poemTitle = poem.title,
                    poetName = poem.poetName,
                    categoryTitle = poem.categoryTitle,
                    firstCouplet = firstCouplet
                )
            )
        }
    }

    suspend fun saveFavoriteWithNote(poem: PoemDetail, note: String) = withContext(Dispatchers.IO) {
        val firstCouplet = poem.blocks.firstOrNull()?.let { b ->
            if (b.secondText != null) "${b.firstText}\n${b.secondText}" else b.firstText
        } ?: poem.title
        dao.upsertFavorite(
            FavoriteEntity(
                poemId = poem.id,
                poetId = poem.poetId,
                poemTitle = poem.title,
                poetName = poem.poetName,
                categoryTitle = poem.categoryTitle,
                firstCouplet = firstCouplet,
                personalNote = note.trim()
            )
        )
    }

    suspend fun removeFavorite(poemId: Int) = withContext(Dispatchers.IO) {
        dao.deleteFavorite(poemId)
    }
}
