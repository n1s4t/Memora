package com.example.network

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.model.GitHubReleaseInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GitHubUpdateChecker {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun checkLatestRelease(
        repoPath: String, // e.g. "n1s4t/memora" or "owner/repo"
        currentVersionName: String // e.g. "1.0"
    ): Result<GitHubReleaseInfo?> = withContext(Dispatchers.IO) {
        val cleanRepo = repoPath.trim().removePrefix("https://github.com/").removeSuffix("/").trim()
        if (!cleanRepo.contains("/")) {
            return@withContext Result.failure(IllegalArgumentException("Invalid repository format. Please use 'owner/repo' (e.g. n1s4t/memora)"))
        }

        val apiUrl = "https://api.github.com/repos/$cleanRepo/releases/latest"

        try {
            val request = Request.Builder()
                .url(apiUrl)
                .header("Accept", "application/vnd.github.v3+json")
                .header("User-Agent", "Memora-App-Android")
                .build()

            val response = client.newCall(request).execute()
            val code = response.code
            val bodyString = response.body?.string()

            if (code == 404) {
                return@withContext Result.failure(Exception("No GitHub releases found for '$cleanRepo'. Please create a Release on GitHub first."))
            }

            if (!response.isSuccessful || bodyString.isNullOrBlank()) {
                return@withContext Result.failure(Exception("GitHub API returned error code: $code"))
            }

            val json = JSONObject(bodyString)
            val tagName = json.optString("tag_name", "v1.0")
            val releaseTitle = json.optString("name", tagName)
            val releaseNotes = json.optString("body", "No release notes provided.")
            val htmlUrl = json.optString("html_url", "https://github.com/$cleanRepo/releases")
            val publishedAt = json.optString("published_at", "")

            // Find APK in release assets if available
            var apkDownloadUrl = htmlUrl
            val assetsArray = json.optJSONArray("assets")
            if (assetsArray != null && assetsArray.length() > 0) {
                for (i in 0 until assetsArray.length()) {
                    val asset = assetsArray.getJSONObject(i)
                    val assetName = asset.optString("name", "")
                    if (assetName.endsWith(".apk", ignoreCase = true)) {
                        apkDownloadUrl = asset.optString("browser_download_url", htmlUrl)
                        break
                    }
                }
            }

            val cleanTag = cleanVersionString(tagName)
            val cleanCurrent = cleanVersionString(currentVersionName)
            val isNewer = isVersionNewer(cleanTag, cleanCurrent)

            val info = GitHubReleaseInfo(
                tagName = tagName,
                versionName = cleanTag,
                releaseTitle = releaseTitle,
                releaseNotes = releaseNotes,
                htmlUrl = htmlUrl,
                downloadUrl = apkDownloadUrl,
                publishedAt = publishedAt,
                isNewer = isNewer
            )

            Result.success(info)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun cleanVersionString(version: String): String {
        return version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .split("-").firstOrNull() ?: version
    }

    /**
     * Compares semantic version strings e.g. "1.1" vs "1.0" or "2.0.1" vs "1.9.9"
     */
    fun isVersionNewer(remoteVersion: String, localVersion: String): Boolean {
        try {
            val remoteParts = remoteVersion.split(".").mapNotNull { it.toIntOrNull() }
            val localParts = localVersion.split(".").mapNotNull { it.toIntOrNull() }

            val maxLen = maxOf(remoteParts.size, localParts.size)
            for (i in 0 until maxLen) {
                val r = remoteParts.getOrElse(i) { 0 }
                val l = localParts.getOrElse(i) { 0 }
                if (r > l) return true
                if (r < l) return false
            }
            return false
        } catch (e: Exception) {
            return remoteVersion.compareTo(localVersion, ignoreCase = true) > 0
        }
    }

    fun openUrl(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback
        }
    }
}
