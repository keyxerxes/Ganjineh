package com.example.data.download

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import java.util.concurrent.TimeUnit
import javax.xml.parsers.DocumentBuilderFactory

data class GdbCatalogEntry(
    val catName: String,
    val poetId: Int,
    val catId: Int,
    val downloadUrl: String,
    val fileExt: String,
    val imageUrl: String?,
    val fileSizeBytes: Long,
    val lowestPoemId: Int,
    val pubDate: String?
)

object GdbCatalogParser {
    const val CATALOG_URL = "https://i.ganjoor.net/android/androidgdbs.xml"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    suspend fun fetchCatalog(url: String = CATALOG_URL): Result<List<GdbCatalogEntry>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "GanjinehAndroid/2.0")
                    .header("Cache-Control", "no-cache")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("خطا در دریافت فهرست بسته‌های گنجور (${response.code})")
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) {
                        error("پاسخ خالی از سرور بسته‌های گنجور")
                    }
                    parseXml(body)
                }
            }
        }

    fun parseXml(xmlContent: String): List<GdbCatalogEntry> {
        val cleaned = xmlContent.trimStart('\uFEFF', ' ', '\n', '\r', '\t')
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            isExpandEntityReferences = false
            runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
        }
        val document = factory.newDocumentBuilder().parse(InputSource(StringReader(cleaned)))
        val nodes = document.getElementsByTagName("gdb")
        val results = mutableListOf<GdbCatalogEntry>()

        for (i in 0 until nodes.length) {
            val element = nodes.item(i) as? Element ?: continue
            val poetId = element.childText("PoetID")?.toIntOrNull() ?: continue
            val catId = element.childText("CatID")?.toIntOrNull() ?: 0
            val downloadUrl = element.childText("DownloadUrl")?.trim().orEmpty()
            if (downloadUrl.isBlank() || !isAllowedDownloadUrl(downloadUrl)) continue
            val catName = element.childText("CatName")?.trim().orEmpty()
            val fileExt = element.childText("FileExt")?.trim().orEmpty()
            val imageUrl = element.childText("ImageUrl")?.trim()?.takeIf { it.isNotBlank() }
            val fileSize = element.childText("FileSizeInByte")?.toLongOrNull() ?: 0L
            val lowestPoemId = element.childText("LowestPoemID")?.toIntOrNull() ?: 0
            val pubDate = element.childText("PubDate")?.trim()?.takeIf { it.isNotBlank() }

            results.add(
                GdbCatalogEntry(
                    catName = catName,
                    poetId = poetId,
                    catId = catId,
                    downloadUrl = downloadUrl,
                    fileExt = fileExt,
                    imageUrl = imageUrl,
                    fileSizeBytes = fileSize,
                    lowestPoemId = lowestPoemId,
                    pubDate = pubDate
                )
            )
        }
        return results
    }

    private fun Element.childText(tag: String): String? {
        val list = getElementsByTagName(tag)
        if (list.length == 0) return null
        return list.item(0)?.textContent
    }

    private fun isAllowedDownloadUrl(url: String): Boolean {
        return url.startsWith("https://") || url.startsWith("http://")
    }
}
