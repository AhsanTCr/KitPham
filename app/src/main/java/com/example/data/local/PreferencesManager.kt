package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kitpham_prefs")

data class CachedReleasePrefs(
    val etag: String = "",
    val tagName: String = "",
    val title: String = "",
    val releaseUrl: String = "",
    val highlightsCsv: String = "",
    val sha256: String = "",
    val isForced: Boolean = false
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val HAS_SEEN_INTRO = booleanPreferencesKey("has_seen_intro")
        val DISMISSED_UPDATE_TAG = stringPreferencesKey("dismissed_update_tag")
        val GITHUB_ETAG = stringPreferencesKey("github_etag")
        val CACHED_TAG = stringPreferencesKey("cached_release_tag")
        val CACHED_TITLE = stringPreferencesKey("cached_release_title")
        val CACHED_URL = stringPreferencesKey("cached_release_url")
        val CACHED_HIGHLIGHTS = stringPreferencesKey("cached_release_highlights")
        val CACHED_SHA256 = stringPreferencesKey("cached_release_sha256")
        val CACHED_FORCED = booleanPreferencesKey("cached_release_forced")
    }

    val languageFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LANGUAGE] ?: "en"
    }

    val hasSeenIntroFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.HAS_SEEN_INTRO] ?: false
    }

    val dismissedUpdateTagFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.DISMISSED_UPDATE_TAG] ?: ""
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = code
        }
    }

    suspend fun setHasSeenIntro(seen: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_INTRO] = seen
        }
    }

    suspend fun setDismissedUpdateTag(tag: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DISMISSED_UPDATE_TAG] = tag
        }
    }

    suspend fun getCachedRelease(): CachedReleasePrefs {
        val prefs = context.dataStore.data.first()
        return CachedReleasePrefs(
            etag = prefs[Keys.GITHUB_ETAG].orEmpty(),
            tagName = prefs[Keys.CACHED_TAG].orEmpty(),
            title = prefs[Keys.CACHED_TITLE].orEmpty(),
            releaseUrl = prefs[Keys.CACHED_URL].orEmpty(),
            highlightsCsv = prefs[Keys.CACHED_HIGHLIGHTS].orEmpty(),
            sha256 = prefs[Keys.CACHED_SHA256].orEmpty(),
            isForced = prefs[Keys.CACHED_FORCED] ?: false
        )
    }

    suspend fun saveCachedRelease(cache: CachedReleasePrefs) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GITHUB_ETAG] = cache.etag
            prefs[Keys.CACHED_TAG] = cache.tagName
            prefs[Keys.CACHED_TITLE] = cache.title
            prefs[Keys.CACHED_URL] = cache.releaseUrl
            prefs[Keys.CACHED_HIGHLIGHTS] = cache.highlightsCsv
            prefs[Keys.CACHED_SHA256] = cache.sha256
            prefs[Keys.CACHED_FORCED] = cache.isForced
        }
    }
}
