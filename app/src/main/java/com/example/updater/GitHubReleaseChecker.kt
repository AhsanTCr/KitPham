package com.example.updater

import android.util.Xml
import com.example.data.local.CachedReleasePrefs
import com.example.data.local.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val title: String,
    val releaseUrl: String,
    val highlights: List<String>,
    val sha256Checksum: String? = null,
    val isForcedUpdate: Boolean = false
)

sealed interface ReleaseFetchResult {
    data class Success(val release: ReleaseInfo, val fromCache: Boolean = false) : ReleaseFetchResult
    data object NoReleasesFound : ReleaseFetchResult
    data class Error(val message: String) : ReleaseFetchResult
}

class GitHubReleaseChecker(private val prefs: PreferencesManager) {

    suspend fun fetchLatestRelease(): ReleaseFetchResult = withContext(Dispatchers.IO) {
        val repo = AppConfig.GITHUB_RELEASES_REPO
        val cache = prefs.getCachedRelease()

        // 1. Primary: GitHub REST API /releases/latest with ETag
        val latestApi = tryApiLatest(repo, cache)
        if (latestApi is ReleaseFetchResult.Success) return@withContext latestApi

        // 2. Secondary: GitHub REST API /releases?per_page=10
        val listApi = tryApiReleasesList(repo)
        if (listApi is ReleaseFetchResult.Success) return@withContext listApi

        // 3. Fallback A (Rate-Limit-Free): GitHub Web /releases/latest + expanded_assets
        val webFallback = tryWebLatestFallback(repo)
        if (webFallback is ReleaseFetchResult.Success) return@withContext webFallback

        // 4. Fallback B (Rate-Limit-Free): GitHub /releases.atom RSS feed
        val atomFallback = tryAtomFeedFallback(repo)
        if (atomFallback is ReleaseFetchResult.Success) return@withContext atomFallback

        // Fallback to cached release if network is unavailable
        if (cache.tagName.isNotBlank()) {
            return@withContext ReleaseFetchResult.Success(
                release = ReleaseInfo(
                    tagName = cache.tagName,
                    versionName = cleanVersionString(cache.tagName),
                    title = cache.title.ifBlank { "KitPham ${cache.tagName}" },
                    releaseUrl = AppConfig.normalizeHttpsUrl(cache.releaseUrl),
                    highlights = cache.highlightsCsv.split("\n").filter { it.isNotBlank() },
                    sha256Checksum = cache.sha256.ifBlank { null },
                    isForcedUpdate = cache.isForced
                ),
                fromCache = true
            )
        }

        if (latestApi is ReleaseFetchResult.NoReleasesFound || listApi is ReleaseFetchResult.NoReleasesFound) {
            ReleaseFetchResult.NoReleasesFound
        } else {
            ReleaseFetchResult.Error("Unable to reach GitHub Releases right now.")
        }
    }

    private fun tryApiLatest(repo: String, cache: CachedReleasePrefs): ReleaseFetchResult {
        return try {
            val conn = openGet("https://api.github.com/repos/$repo/releases/latest").apply {
                setRequestProperty("Accept", "application/vnd.github+json")
                if (cache.etag.isNotBlank() && cache.tagName.isNotBlank()) {
                    setRequestProperty("If-None-Match", cache.etag)
                }
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_MODIFIED && cache.tagName.isNotBlank()) {
                return ReleaseFetchResult.Success(
                    release = ReleaseInfo(
                        tagName = cache.tagName,
                        versionName = cleanVersionString(cache.tagName),
                        title = cache.title.ifBlank { "KitPham ${cache.tagName}" },
                        releaseUrl = AppConfig.normalizeHttpsUrl(cache.releaseUrl),
                        highlights = cache.highlightsCsv.split("\n").filter { it.isNotBlank() },
                        sha256Checksum = cache.sha256.ifBlank { null },
                        isForcedUpdate = cache.isForced
                    ),
                    fromCache = true
                )
            }
            if (code == 200) {
                val etag = conn.getHeaderField("ETag").orEmpty()
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val info = parseReleaseJson(json)
                if (info != null) {
                    saveReleaseToCache(info, etag)
                    return ReleaseFetchResult.Success(info)
                }
            }
            if (code == 404) ReleaseFetchResult.NoReleasesFound else ReleaseFetchResult.Error("HTTP $code")
        } catch (e: Exception) {
            ReleaseFetchResult.Error(e.localizedMessage ?: "API lookup failed")
        }
    }

    private fun tryApiReleasesList(repo: String): ReleaseFetchResult {
        return try {
            val conn = openGet("https://api.github.com/repos/$repo/releases?per_page=10").apply {
                setRequestProperty("Accept", "application/vnd.github+json")
            }
            if (conn.responseCode == 200) {
                val arr = JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    if (obj.optBoolean("draft", false)) continue
                    val info = parseReleaseJson(obj)
                    if (info != null) {
                        saveReleaseToCache(info, "")
                        return ReleaseFetchResult.Success(info)
                    }
                }
                return ReleaseFetchResult.NoReleasesFound
            }
            ReleaseFetchResult.Error("HTTP ${conn.responseCode}")
        } catch (e: Exception) {
            ReleaseFetchResult.Error(e.localizedMessage ?: "Releases list failed")
        }
    }

    private fun tryWebLatestFallback(repo: String): ReleaseFetchResult {
        return try {
            val conn = openGet("https://github.com/$repo/releases/latest").apply {
                instanceFollowRedirects = true
            }
            if (conn.responseCode !in 200..299) return ReleaseFetchResult.NoReleasesFound
            val finalUrl = conn.url?.toString().orEmpty()
            val html = conn.inputStream.bufferedReader().use { it.readText() }

            val tagMatch = Regex("/releases/tag/([^\"/?#\\s]+)").find(finalUrl)
                ?: Regex("/$repo/releases/tag/([^\"/?#\\s]+)").find(html)
                ?: return ReleaseFetchResult.NoReleasesFound
            val tag = tagMatch.groupValues[1]
            val releaseUrl = AppConfig.normalizeHttpsUrl("https://github.com/$repo/releases/tag/$tag")

            // Check expanded_assets for .sha256 download URL
            var shaText: String? = null
            runCatching {
                val assetsConn = openGet("https://github.com/$repo/releases/expanded_assets/$tag")
                if (assetsConn.responseCode == 200) {
                    val assetsHtml = assetsConn.inputStream.bufferedReader().use { it.readText() }
                    val shaMatch = Regex("href=\"(/$repo/releases/download/[^\"]+\\.sha256)\"").find(assetsHtml)
                    if (shaMatch != null) {
                        shaText = fetchShortText("https://github.com${shaMatch.groupValues[1]}")
                    }
                }
            }

            val info = ReleaseInfo(
                tagName = tag,
                versionName = cleanVersionString(tag),
                title = "KitPham $tag",
                releaseUrl = releaseUrl,
                highlights = listOf("Latest KitPham release published on GitHub Releases."),
                sha256Checksum = shaText
            )
            saveReleaseToCache(info, "")
            ReleaseFetchResult.Success(info)
        } catch (_: Exception) {
            ReleaseFetchResult.NoReleasesFound
        }
    }

    private fun tryAtomFeedFallback(repo: String): ReleaseFetchResult {
        return try {
            val conn = openGet("https://github.com/$repo/releases.atom")
            if (conn.responseCode != 200) return ReleaseFetchResult.NoReleasesFound
            val xmlText = conn.inputStream.bufferedReader().use { it.readText() }

            val parser = Xml.newPullParser()
            parser.setInput(StringReader(xmlText))
            var inEntry = false
            var currentTag = ""
            var title = ""
            var link = ""
            var idTag = ""

            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> {
                        currentTag = parser.name
                        if (currentTag == "entry") inEntry = true
                        if (inEntry && currentTag == "link") {
                            link = parser.getAttributeValue(null, "href").orEmpty()
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (inEntry) {
                            when (currentTag) {
                                "title" -> if (title.isBlank()) title = parser.text.trim()
                                "id" -> if (idTag.isBlank()) idTag = parser.text.trim()
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name == "entry" && inEntry) break
                        currentTag = ""
                    }
                }
                event = parser.next()
            }

            val tagFromId = idTag.substringAfterLast("/").takeIf { it.isNotBlank() }
                ?: link.substringAfterLast("/").takeIf { it.isNotBlank() }
                ?: return ReleaseFetchResult.NoReleasesFound

            val info = ReleaseInfo(
                tagName = tagFromId,
                versionName = cleanVersionString(tagFromId),
                title = title.ifBlank { "KitPham $tagFromId" },
                releaseUrl = AppConfig.normalizeHttpsUrl(link),
                highlights = listOf("New KitPham release available via GitHub Releases.")
            )
            saveReleaseToCache(info, "")
            ReleaseFetchResult.Success(info)
        } catch (_: Exception) {
            ReleaseFetchResult.NoReleasesFound
        }
    }

    private fun parseReleaseJson(json: JSONObject): ReleaseInfo? {
        val tagName = json.optString("tag_name").trim()
        if (tagName.isBlank()) return null
        val name = json.optString("name").ifBlank { "KitPham $tagName" }
        val htmlUrl = AppConfig.normalizeHttpsUrl(json.optString("html_url"))
        val body = json.optString("body")

        val highlights = body.lines()
            .map { it.trim().removePrefix("- ").removePrefix("* ").trim() }
            .filter { it.isNotBlank() && !it.startsWith("[MIN_VERSION") && !it.startsWith("[REQUIRED") && !it.startsWith("##") }
            .take(5)
            .ifEmpty { listOf("Updated KitPham build with performance & clinical improvements.") }

        var sha256Text: String? = null
        val assets = json.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val assetName = asset.optString("name")
                if (assetName.endsWith(".sha256", ignoreCase = true)) {
                    val dl = asset.optString("browser_download_url")
                    if (dl.startsWith("https://")) {
                        sha256Text = fetchShortText(dl)
                    }
                    break
                }
            }
        }

        val forcedFlag = body.contains("[REQUIRED]", ignoreCase = true) ||
            Regex("\\[MIN_VERSION:\\s*([^\\]]+)\\]", RegexOption.IGNORE_CASE).find(body)?.let { match ->
                compareSemVer(match.groupValues[1], AppConfig.INSTALLED_VERSION) > 0
            } == true

        return ReleaseInfo(
            tagName = tagName,
            versionName = cleanVersionString(tagName),
            title = name,
            releaseUrl = htmlUrl,
            highlights = highlights,
            sha256Checksum = sha256Text,
            isForcedUpdate = forcedFlag
        )
    }

    private suspend fun saveReleaseToCacheSync(info: ReleaseInfo, etag: String) {
        prefs.saveCachedRelease(
            CachedReleasePrefs(
                etag = etag,
                tagName = info.tagName,
                title = info.title,
                releaseUrl = info.releaseUrl,
                highlightsCsv = info.highlights.joinToString("\n"),
                sha256 = info.sha256Checksum.orEmpty(),
                isForced = info.isForcedUpdate
            )
        )
    }

    private fun saveReleaseToCache(info: ReleaseInfo, etag: String) {
        kotlinx.coroutines.runBlocking {
            saveReleaseToCacheSync(info, etag)
        }
    }

    private fun fetchShortText(url: String): String? {
        return try {
            val conn = openGet(url)
            if (conn.responseCode == 200) {
                conn.inputStream.bufferedReader().use { it.readText() }
                    .trim()
                    .split(Regex("\\s+"))
                    .firstOrNull()
                    ?.takeIf { it.length >= 32 }
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun openGet(url: String): HttpURLConnection {
        return (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("User-Agent", "KitPham-Android/${AppConfig.INSTALLED_VERSION}")
        }
    }

    companion object {
        fun cleanVersionString(raw: String): String {
            return raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore("+")
                .substringBefore("-")
                .trim()
        }

        fun parseSemVer(raw: String): List<Int> {
            val clean = cleanVersionString(raw)
            if (clean.isBlank()) return listOf(0, 0, 0)
            val parts = clean.split(".").map { it.toIntOrNull() ?: 0 }
            return listOf(
                parts.getOrElse(0) { 0 },
                parts.getOrElse(1) { 0 },
                parts.getOrElse(2) { 0 }
            )
        }

        fun compareSemVer(remote: String, installed: String): Int {
            val r = parseSemVer(remote)
            val i = parseSemVer(installed)
            for (idx in 0..2) {
                if (r[idx] != i[idx]) return r[idx].compareTo(i[idx])
            }
            return 0
        }
    }
}
