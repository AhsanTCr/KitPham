package com.example.updater

import android.net.Uri
import com.example.BuildConfig

object AppConfig {
    val GITHUB_RELEASES_REPO: String = BuildConfig.GITHUB_REPO.takeIf { it.isNotBlank() }
        ?: "ahsantcr/KitPham"

    val PLAYSTORE_UPDATE_URL: String =
        "https://github.com/$GITHUB_RELEASES_REPO/releases/latest"

    val INSTALLED_VERSION: String = BuildConfig.VERSION_NAME
    val INSTALLED_BUILD_NUMBER: Int = BuildConfig.VERSION_CODE

    fun normalizeHttpsUrl(rawUrl: String?): String {
        val candidate = rawUrl?.trim().orEmpty()
        if (candidate.isBlank()) return PLAYSTORE_UPDATE_URL
        val parsed = runCatching { Uri.parse(candidate) }.getOrNull() ?: return PLAYSTORE_UPDATE_URL
        val scheme = parsed.scheme?.lowercase()
        val host = parsed.host
        return if (scheme == "https" && !host.isNullOrBlank()) {
            parsed.toString()
        } else {
            PLAYSTORE_UPDATE_URL
        }
    }
}
