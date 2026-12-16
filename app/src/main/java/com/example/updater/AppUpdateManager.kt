package com.example.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.local.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val message: String) : UpdateUiState
    data class UpdateAvailable(
        val release: ReleaseInfo,
        val showDialog: Boolean,
        val showHomeBanner: Boolean
    ) : UpdateUiState
    data class Error(val message: String) : UpdateUiState
}

class AppUpdateManager(
    private val prefs: PreferencesManager,
    private val checker: GitHubReleaseChecker
) {
    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    private var autoChecked = false

    fun checkOnLaunch(scope: CoroutineScope) {
        if (autoChecked) return
        autoChecked = true
        scope.launch {
            runCheck(manual = false)
        }
    }

    fun checkManually(scope: CoroutineScope) {
        scope.launch {
            _state.value = UpdateUiState.Checking
            runCheck(manual = true)
        }
    }

    private suspend fun runCheck(manual: Boolean) {
        when (val res = checker.fetchLatestRelease()) {
            is ReleaseFetchResult.Success -> {
                val remote = res.release
                val isNewer = GitHubReleaseChecker.compareSemVer(
                    remote.versionName,
                    AppConfig.INSTALLED_VERSION
                ) > 0 || remote.isForcedUpdate

                if (isNewer) {
                    val dismissedTag = prefs.dismissedUpdateTagFlow.first()
                    val wasDismissed = !remote.isForcedUpdate && dismissedTag == remote.tagName
                    _state.value = UpdateUiState.UpdateAvailable(
                        release = remote,
                        showDialog = manual || !wasDismissed,
                        showHomeBanner = !wasDismissed || remote.isForcedUpdate
                    )
                } else {
                    _state.value = if (manual) {
                        UpdateUiState.UpToDate("You are on the latest version (v${AppConfig.INSTALLED_VERSION}).")
                    } else {
                        UpdateUiState.Idle
                    }
                }
            }
            ReleaseFetchResult.NoReleasesFound -> {
                _state.value = if (manual) {
                    UpdateUiState.UpToDate("Installed v${AppConfig.INSTALLED_VERSION} is current.")
                } else {
                    UpdateUiState.Idle
                }
            }
            is ReleaseFetchResult.Error -> {
                _state.value = if (manual) {
                    UpdateUiState.Error(res.message)
                } else {
                    UpdateUiState.Idle
                }
            }
        }
    }

    fun openUpdateDialog() {
        val cur = _state.value
        if (cur is UpdateUiState.UpdateAvailable) {
            _state.value = cur.copy(showDialog = true)
        }
    }

    fun dismissOptionalDialog(scope: CoroutineScope) {
        val cur = _state.value
        if (cur is UpdateUiState.UpdateAvailable && !cur.release.isForcedUpdate) {
            _state.value = cur.copy(showDialog = false)
            scope.launch {
                prefs.setDismissedUpdateTag(cur.release.tagName)
            }
        }
    }

    fun dismissHomeBanner(scope: CoroutineScope) {
        val cur = _state.value
        if (cur is UpdateUiState.UpdateAvailable && !cur.release.isForcedUpdate) {
            _state.value = cur.copy(showHomeBanner = false, showDialog = false)
            scope.launch {
                prefs.setDismissedUpdateTag(cur.release.tagName)
            }
        }
    }

    fun clearManualNotice() {
        val cur = _state.value
        if (cur is UpdateUiState.UpToDate || cur is UpdateUiState.Error) {
            _state.value = UpdateUiState.Idle
        }
    }

    fun openExternalUpdateBrowser(context: Context, releaseUrl: String? = null) {
        val safeUrl = AppConfig.normalizeHttpsUrl(releaseUrl ?: AppConfig.PLAYSTORE_UPDATE_URL)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Open $safeUrl in your browser.", Toast.LENGTH_LONG).show()
        }
    }
}
