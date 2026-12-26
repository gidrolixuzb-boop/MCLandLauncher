package com.mcland.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Fetches MCLand runtime/APK release manifests hosted on Google Drive
 * (supports direct `uc?export=download&id=...` URLs or Google Drive API v3 `alt=media` links).
 */
class DriveManifestClient {

    suspend fun fetchManifest(manifestUrl: String): Result<DriveManifest> = withContext(Dispatchers.IO) {
        runCatching {
            require(manifestUrl.startsWith("https://")) {
                "Google Drive manifest URL must use HTTPS"
            }
            val conn = (URL(manifestUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 15_000
                instanceFollowRedirects = true
            }
            val code = conn.responseCode
            require(code in 200..299) { "Drive manifest returned HTTP $code" }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            parseManifest(body)
        }
    }

    fun parseManifest(jsonText: String): DriveManifest {
        val root = JSONObject(jsonText)
        val apkObj = root.optJSONObject("latestApk")
        val latestApk = apkObj?.let { parseEntry(it) }
        val runtimesArr = root.optJSONArray("runtimes")
        val runtimes = buildList {
            if (runtimesArr != null) {
                for (i in 0 until runtimesArr.length()) {
                    add(parseEntry(runtimesArr.getJSONObject(i)))
                }
            }
        }
        return DriveManifest(
            schemaVersion = root.optInt("schemaVersion", 1),
            updatedAt = root.optString("updatedAt", "unknown"),
            latestApk = latestApk,
            runtimes = runtimes
        )
    }

    private fun parseEntry(obj: JSONObject): DriveManifestEntry {
        val fileId = obj.optString("fileId", "")
        val directUrl = obj.optString("downloadUrl", "").ifBlank {
            if (fileId.isNotBlank()) "https://drive.google.com/uc?export=download&id=$fileId" else ""
        }
        return DriveManifestEntry(
            id = obj.getString("id"),
            name = obj.getString("name"),
            version = obj.optString("version", "1.0.0"),
            fileId = fileId,
            downloadUrl = directUrl,
            sha256 = obj.optString("sha256", ""),
            sizeBytes = obj.optLong("sizeBytes", 0L)
        )
    }

    suspend fun downloadFile(
        entry: DriveManifestEntry,
        targetFile: File,
        onProgress: (Float, Long, Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            require(entry.downloadUrl.startsWith("https://")) { "Invalid Drive download URL" }
            targetFile.parentFile?.mkdirs()
            val conn = (URL(entry.downloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
            }
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: entry.sizeBytes.coerceAtLeast(1L)
            var downloaded = 0L
            conn.inputStream.use { input ->
                targetFile.outputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f), downloaded, total)
                    }
                }
            }
            if (entry.sha256.isNotBlank()) {
                val actual = sha256Of(targetFile)
                require(actual.equals(entry.sha256, ignoreCase = true)) {
                    "SHA-256 mismatch for ${entry.name}: expected ${entry.sha256.take(12)}..., got ${actual.take(12)}..."
                }
            }
            targetFile
        }
    }

    private fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(8192)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
