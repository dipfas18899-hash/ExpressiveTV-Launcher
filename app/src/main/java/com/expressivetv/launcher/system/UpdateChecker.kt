package com.expressivetv.launcher.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.expressivetv.launcher.data.ReleaseAssetInfo
import com.expressivetv.launcher.data.RemoteReleaseInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object SemanticVersionComparator {

    fun normalize(raw: String): String {
        return raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
            .trim()
    }

    fun isNewer(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = parseParts(remoteTag) ?: return false
        val currentParts = parseParts(currentVersion) ?: return false
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    private fun parseParts(raw: String): List<Int>? {
        val normalized = normalize(raw)
        if (normalized.isEmpty()) return null
        val segments = normalized.split(".")
        if (segments.any { it.isEmpty() || it.any { ch -> !ch.isDigit() } }) return null
        return segments.map { it.toIntOrNull() ?: return null }
    }
}

object GitHubReleaseParser {

    fun parseLatestRelease(jsonBody: String): Result<RemoteReleaseInfo> = runCatching {
        val root = JSONObject(jsonBody)
        val tagName = root.optString("tag_name", "").trim()
        require(tagName.isNotEmpty()) { "Release response missing tag_name." }

        val title = root.optString("name", tagName).trim().ifBlank { tagName }
        val changelog = root.optString("body", "").trim()
        val htmlUrl = root.optString("html_url", "").trim()

        var apkAsset: ReleaseAssetInfo? = null
        val assets = root.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "").trim()
                val downloadUrl = asset.optString("browser_download_url", "").trim()
                val size = asset.optLong("size", 0L)
                val rawDigest = asset.optString("digest", "").trim()
                val sha256 = rawDigest.removePrefix("sha256:").takeIf {
                    rawDigest.startsWith("sha256:", ignoreCase = true) && it.length == 64
                }
                if (name.endsWith(".apk", ignoreCase = true) &&
                    downloadUrl.startsWith("https://", ignoreCase = true)
                ) {
                    apkAsset = ReleaseAssetInfo(
                        name = name,
                        downloadUrl = downloadUrl,
                        sizeBytes = size,
                        sha256Digest = sha256
                    )
                    break
                }
            }
        }

        RemoteReleaseInfo(
            tagName = tagName,
            versionName = SemanticVersionComparator.normalize(tagName),
            title = title,
            changelog = changelog,
            htmlUrl = htmlUrl,
            apkAsset = apkAsset
        )
    }
}

object UpdateChecker {

    const val REPOSITORY_SLUG = "dipfas18899-hash/ExpressiveTV-Launcher"
    const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/$REPOSITORY_SLUG/releases/latest"

    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val MAX_REDIRECTS = 5

    suspend fun checkForUpdate(currentVersion: String): Result<RemoteReleaseInfo?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(LATEST_RELEASE_API_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                    setRequestProperty("User-Agent", "ExpressiveTV-Launcher/$currentVersion")
                }
                try {
                    val code = conn.responseCode
                    if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                        return@runCatching null
                    }
                    check(code in 200..299) {
                        "GitHub API returned HTTP $code"
                    }
                    val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val release = GitHubReleaseParser.parseLatestRelease(body).getOrThrow()
                    if (SemanticVersionComparator.isNewer(release.tagName, currentVersion)) {
                        release
                    } else {
                        null
                    }
                } finally {
                    conn.disconnect()
                }
            }
        }

    suspend fun downloadApk(
        context: Context,
        release: RemoteReleaseInfo,
        currentVersion: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val asset = release.apkAsset
                ?: error("Release ${release.tagName} does not include an attached APK.")
            require(asset.downloadUrl.startsWith("https://", ignoreCase = true)) {
                "Refusing non-HTTPS APK download URL."
            }

            val updatesDir = File(context.filesDir, "updates").apply { mkdirs() }
            // Remove stale previous downloads to keep 2GB RAM/storage devices tidy.
            updatesDir.listFiles()?.forEach { oldFile ->
                if (oldFile.isFile) runCatching { oldFile.delete() }
            }

            val safeName = "ExpressiveTV-Launcher-${SemanticVersionComparator.normalize(release.tagName)}.apk"
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val tempFile = File(updatesDir, "$safeName.part")
            val finalFile = File(updatesDir, safeName)

            val connection = openHttpsWithRedirects(asset.downloadUrl, currentVersion)
            try {
                val code = connection.responseCode
                check(code in 200..299) { "APK download failed with HTTP $code" }
                val totalBytes = connection.contentLengthLong.takeIf { it > 0L } ?: asset.sizeBytes
                val digest = MessageDigest.getInstance("SHA-256")
                var downloaded = 0L
                var lastReportMs = 0L

                connection.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportMs >= 100L || downloaded == totalBytes) {
                                lastReportMs = now
                                onProgress(downloaded, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }

                onProgress(downloaded, totalBytes.coerceAtLeast(downloaded))
                check(downloaded > 0L) { "Downloaded APK file is empty." }

                // Verify ZIP/APK magic bytes ('PK\x03\x04').
                val header = ByteArray(4)
                tempFile.inputStream().use { input -> input.read(header) }
                check(
                    header[0] == 0x50.toByte() &&
                        header[1] == 0x4B.toByte() &&
                        header[2] == 0x03.toByte() &&
                        header[3] == 0x04.toByte()
                ) { "Downloaded file is not a valid Android APK archive." }

                // Verify SHA-256 digest when provided by GitHub Releases API.
                asset.sha256Digest?.let { expected ->
                    val actual = digest.digest().joinToString("") { "%02x".format(it) }
                    check(actual.equals(expected, ignoreCase = true)) {
                        "APK integrity check failed (SHA-256 mismatch)."
                    }
                }

                if (finalFile.exists()) finalFile.delete()
                check(tempFile.renameTo(finalFile)) { "Could not finalize downloaded APK." }
                finalFile
            } catch (t: Throwable) {
                runCatching { tempFile.delete() }
                throw t
            } finally {
                connection.disconnect()
            }
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openReleasePage(context: Context, url: String): Boolean {
        if (!url.startsWith("https://", ignoreCase = true)) return false
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun openHttpsWithRedirects(initialUrl: String, currentVersion: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS + 1) {
            require(currentUrl.startsWith("https://", ignoreCase = true)) {
                "Blocked non-HTTPS redirect during update download."
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/octet-stream")
                setRequestProperty("User-Agent", "ExpressiveTV-Launcher/$currentVersion")
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                check(!location.isNullOrBlank()) { "Redirect missing Location header." }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        error("Too many redirects while downloading update APK.")
    }
}
