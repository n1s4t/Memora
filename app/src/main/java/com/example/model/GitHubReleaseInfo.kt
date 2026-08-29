package com.example.model

data class GitHubReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val downloadUrl: String,
    val publishedAt: String,
    val isNewer: Boolean
)

sealed class UpdateCheckState {
    object Idle : UpdateCheckState()
    object Checking : UpdateCheckState()
    data class UpdateAvailable(val releaseInfo: GitHubReleaseInfo) : UpdateCheckState()
    data class UpToDate(val currentVersion: String, val checkedAt: Long) : UpdateCheckState()
    data class Error(val message: String) : UpdateCheckState()
}
