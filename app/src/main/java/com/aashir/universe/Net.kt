package com.aashir.universe

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

data class ApiResult(val body: String?, val fromCache: Boolean, val rateLimited: Boolean, val error: String?)

class GitHubApi(ctx: Context) {
    private val prefs = ctx.applicationContext.getSharedPreferences("gh_cache", Context.MODE_PRIVATE)

    fun get(path: String, ttlMs: Long = 6 * 3600_000L): ApiResult {
        val now = System.currentTimeMillis()
        val cached = prefs.getString(path, null)
        if (cached != null && now - prefs.getLong("$path#ts", 0) < ttlMs) return ApiResult(cached, true, false, null)
        return try {
            val c = URL("https://api.github.com$path").openConnection() as HttpsURLConnection
            c.connectTimeout = 10_000; c.readTimeout = 10_000
            c.setRequestProperty("Accept", "application/vnd.github+json")
            c.setRequestProperty("User-Agent", "AashirDigitalUniverse-Android")
            val code = c.responseCode
            if (code == 200) {
                val b = c.inputStream.bufferedReader().use { it.readText() }
                prefs.edit().putString(path, b).putLong("$path#ts", now).apply()
                ApiResult(b, false, false, null)
            } else ApiResult(cached, cached != null, code == 403 || code == 429, "HTTP $code")
        } catch (e: Exception) { ApiResult(cached, cached != null, false, e.message) }
    }

    fun clear() = prefs.edit().clear().apply()
}

fun parseApks(repo: String, appName: String, json: String): List<ApkAsset> = try {
    val out = mutableListOf<ApkAsset>()
    val rels = JSONArray(json)
    for (i in 0 until rels.length()) {
        val r = rels.getJSONObject(i)
        if (r.optBoolean("draft")) continue
        val assets = r.optJSONArray("assets") ?: continue
        for (j in 0 until assets.length()) {
            val a = assets.getJSONObject(j)
            val url = a.optString("browser_download_url")
            if (isTrustedApkUrl(repo, url)) {
                val mb = a.optLong("size") / 1_048_576.0
                out += ApkAsset(appName, repo, r.optString("tag_name"), String.format(java.util.Locale.US, "%.1f MB", mb),
                    r.optString("published_at").take(10), url)
            }
        }
    }
    out
} catch (e: Exception) { emptyList() }

data class RepoLive(val homepage: String?, val language: String?, val pushed: String?, val stars: Int, val license: String?)

fun parseRepo(json: String): RepoLive? = try {
    val o = JSONObject(json)
    RepoLive(o.optString("homepage").ifBlank { null }, o.optString("language").takeIf { it != "null" && it.isNotBlank() },
        o.optString("pushed_at").take(10), o.optInt("stargazers_count"),
        o.optJSONObject("license")?.optString("spdx_id"))
} catch (e: Exception) { null }

/** Scans every repo's releases; stops early on rate-limit and falls back to cache / bundled list. */
fun discoverApks(api: GitHubApi): Pair<List<ApkAsset>, String?> {
    val found = LinkedHashMap<String, ApkAsset>()
    KNOWN_APKS.forEach { found[it.url] = it }
    var note: String? = null
    for (p in PROJECTS) {
        val r = api.get("/repos/$OWNER/${p.repo}/releases")
        if (r.rateLimited) { note = "GitHub rate limit reached — showing cached/verified results."; break }
        if (r.body == null && r.error != null && note == null) note = "Could not reach GitHub — showing cached/verified results."
        r.body?.let { parseApks(p.repo, p.name, it).forEach { a -> found[a.url] = a } }
    }
    return found.values.toList() to note
}
