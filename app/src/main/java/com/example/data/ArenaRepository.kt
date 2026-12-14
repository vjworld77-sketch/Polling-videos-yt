package com.example.data

import androidx.core.text.HtmlCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class ArenaRepository {

    companion object {
        const val SHEET_API_URL =
            "https://script.google.com/macros/s/AKfycbybFzo5mjNDSTZBb9nsROge5iSjwKFfMElyB9WFS10XkyM-zJTAfab1QKPhAOTlyYbD/exec"
        const val DEFAULT_BLOGGER_BASE_URL = "https://livegamingarena.blogspot.com"
        const val DEFAULT_ADMIN_URL = "https://www.blogger.com/"
        const val DEFAULT_WHATSAPP_URL = "https://www.whatsapp.com/"
        const val DEFAULT_FACEBOOK_URL = "https://www.facebook.com/"
        const val DEFAULT_INSTAGRAM_URL = "https://www.instagram.com/"
        const val UPI_ID = "ervijaykumar158-2@okaxis"
        const val CONTACT_EMAIL = "humanbookservices@gmail.com"
        private val TEXT_PLAIN_MEDIA = "text/plain; charset=utf-8".toMediaType()
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val oEmbedClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(3, TimeUnit.SECONDS)
        .callTimeout(3, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchArenaData(): Result<ArenaFeedPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(SHEET_API_URL)
                .get()
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Server error ${response.code}")
                }
                val body = response.body?.string()?.trim().orEmpty()
                if (body.isEmpty()) {
                    throw IllegalStateException("Empty response from arena server")
                }
                parseArenaPayload(body)
            }
        }
    }

    private fun parseArenaPayload(rawJson: String): ArenaFeedPayload {
        if (rawJson.startsWith("[")) {
            val arr = JSONArray(rawJson)
            val allStreams = parseStreamsArray(arr)
            val approvedStreams = allStreams.filter { it.approved }
            val pendingCount = allStreams.count { !it.approved }
            val unverified = approvedStreams.count { !it.verified }
            return ArenaFeedPayload(
                streams = approvedStreams,
                pendingCount = pendingCount,
                likes = 4820,
                watching = 53257,
                quota = QuotaInfo(freeUsed = unverified, freeLimit = 10)
            )
        }

        val root = JSONObject(rawJson)
        val streamsArray = root.optJSONArray("streams")
            ?: root.optJSONArray("videos")
            ?: root.optJSONArray("data")
            ?: root.optJSONArray("list")
            ?: root.optJSONArray("items")
            ?: JSONArray()

        val allStreams = parseStreamsArray(streamsArray)
        val approvedStreams = allStreams.filter { it.approved }
        val pendingFromRows = allStreams.count { !it.approved }
        val pendingFromApi = parseIntField(root, listOf("pendingCount", "pending"), pendingFromRows)

        val likes = parseIntField(root, listOf("likes", "totalLikes", "likeCount"), 4820)
        val watching = parseIntField(root, listOf("watching", "viewers", "watchingCount"), 53257)

        val quotaObj = root.optJSONObject("quota")
        val freeLimit = when {
            quotaObj != null -> parseIntField(quotaObj, listOf("limit", "freeLimit", "maxFree", "max"), 10)
            else -> parseIntField(root, listOf("freeLimit", "maxFree", "freeSlotsMax", "limit"), 10)
        }
        val freeUsed = when {
            quotaObj != null -> parseIntField(quotaObj, listOf("used", "freeUsed", "count", "current"), approvedStreams.count { !it.verified })
            else -> parseIntField(root, listOf("freeUsed", "freeCount", "usedFree", "freeSlotsUsed"), approvedStreams.count { !it.verified })
        }

        val blogBase = optNonEmptyString(root, listOf("blogUrl", "bloggerUrl", "blogBaseUrl", "feedBaseUrl"))
        val adminUrl = optNonEmptyString(root, listOf("adminUrl", "dashboardUrl"))
        val whatsappUrl = optNonEmptyString(root, listOf("whatsappUrl", "whatsapp"))
        val facebookUrl = optNonEmptyString(root, listOf("facebookUrl", "facebook"))
        val instagramUrl = optNonEmptyString(root, listOf("instagramUrl", "instagram"))

        return ArenaFeedPayload(
            streams = approvedStreams,
            pendingCount = pendingFromApi,
            likes = likes,
            watching = watching,
            quota = QuotaInfo(freeUsed = freeUsed, freeLimit = freeLimit),
            blogBaseUrl = blogBase,
            adminUrl = adminUrl,
            whatsappUrl = whatsappUrl,
            facebookUrl = facebookUrl,
            instagramUrl = instagramUrl
        )
    }

    private fun parseStreamsArray(arr: JSONArray): List<StreamItem> {
        val list = mutableListOf<StreamItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val rawVid = optNonEmptyString(obj, listOf("videoId", "video_id", "vid", "youtubeId", "url")).orEmpty()
            val videoId = YouTubeUrlParser.extractVideoId(rawVid) ?: rawVid.trim()
            if (videoId.isBlank()) continue

            val id = optNonEmptyString(obj, listOf("id", "rowId", "row", "_id")) ?: "${videoId}_$i"
            val channel = optNonEmptyString(obj, listOf("channel", "channelName", "title", "name", "author"))
                ?: "Live Stream #${i + 1}"
            val votes = parseIntField(obj, listOf("votes", "vote", "score", "points"), 0)
            val verified = parseVerifiedField(obj)
            val durationMinutes = parseDurationMinutes(obj)
            val approved = parseApprovedField(obj)

            list.add(
                StreamItem(
                    id = id,
                    videoId = videoId,
                    channel = channel,
                    votes = votes,
                    verified = verified,
                    durationMinutes = durationMinutes,
                    approved = approved
                )
            )
        }
        return list
    }

    private fun parseDurationMinutes(obj: JSONObject): Int {
        val keys = listOf(
            "durationMinutes",
            "duration_minutes",
            "pkMinutes",
            "pkDuration",
            "duration",
            "timeMinutes",
            "minutes",
            "time"
        )
        for (key in keys) {
            if (!obj.has(key) || obj.isNull(key)) continue
            val raw = obj.opt(key)
            when (raw) {
                is Number -> return raw.toInt().coerceAtLeast(1)
                is String -> {
                    val digits = Regex("\\d+").find(raw)?.value?.toIntOrNull()
                    if (digits != null && digits >= 1) return digits
                }
            }
        }
        return 1
    }

    private fun parseApprovedField(obj: JSONObject): Boolean {
        val approvalKeys = listOf("ok", "approved", "status", "sheetStatus", "isApproved")
        var foundKey = false
        for (key in approvalKeys) {
            if (!obj.has(key) || obj.isNull(key)) continue
            foundKey = true
            val raw = obj.opt(key)
            val result = when (raw) {
                is Boolean -> raw
                is Number -> raw.toInt() == 1
                is String -> {
                    val trimmed = raw.trim().lowercase(Locale.US)
                    trimmed == "ok" ||
                        trimmed == "approved" ||
                        trimmed == "true" ||
                        trimmed == "1" ||
                        trimmed == "yes" ||
                        trimmed == "active" ||
                        trimmed == "live"
                }
                else -> false
            }
            if (result) return true
        }
        // If the backend Sheet script omits status/ok columns altogether (already filtered to OK rows),
        // treat as approved; if a status/ok column is present and didn't match OK, treat as pending.
        return !foundKey
    }

    private fun parseVerifiedField(obj: JSONObject): Boolean {
        val raw = obj.opt("verified") ?: obj.opt("isVerified") ?: obj.opt("vip") ?: return false
        return when (raw) {
            is Boolean -> raw
            is Number -> raw.toInt() == 1
            is String -> raw.equals("true", ignoreCase = true) ||
                raw == "1" ||
                raw.equals("yes", ignoreCase = true) ||
                raw.equals("verified", ignoreCase = true)
            else -> false
        }
    }

    private fun parseIntField(obj: JSONObject, keys: List<String>, default: Int): Int {
        for (key in keys) {
            if (!obj.has(key) || obj.isNull(key)) continue
            val value = obj.opt(key)
            when (value) {
                is Number -> return value.toInt()
                is String -> {
                    val cleaned = value.replace(",", "").trim()
                    cleaned.toIntOrNull()?.let { return it }
                }
            }
        }
        return default
    }

    private fun optNonEmptyString(obj: JSONObject, keys: List<String>): String? {
        for (key in keys) {
            if (!obj.has(key) || obj.isNull(key)) continue
            val str = obj.optString(key, "").trim()
            if (str.isNotEmpty() && !str.equals("null", ignoreCase = true)) {
                return str
            }
        }
        return null
    }

    suspend fun sendLike(): Result<ActionResponse> {
        val payload = JSONObject().apply {
            put("action", "like")
        }
        return postSheetAction(payload)
    }

    suspend fun sendVote(streamId: String, delta: Int = 1): Result<ActionResponse> {
        val payload = JSONObject().apply {
            put("action", "vote")
            put("id", streamId)
            put("delta", delta)
        }
        return postSheetAction(payload)
    }

    suspend fun submitGoLive(
        videoId: String,
        channel: String,
        password: String,
        utr: String,
        durationMinutes: Int
    ): Result<ActionResponse> {
        val payload = JSONObject().apply {
            put("action", "go_live")
            put("videoId", videoId)
            put("channel", channel)
            put("password", password)
            put("utr", utr)
            put("duration", durationMinutes)
            put("durationMinutes", durationMinutes)
            put("pkMinutes", durationMinutes)
            put("status", "pending")
        }
        return postSheetAction(payload)
    }

    private suspend fun postSheetAction(payload: JSONObject): Result<ActionResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val requestBody = payload.toString().toRequestBody(TEXT_PLAIN_MEDIA)
                val request = Request.Builder()
                    .url(SHEET_API_URL)
                    .post(requestBody)
                    .header("Content-Type", "text/plain; charset=utf-8")
                    .build()

                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string()?.trim().orEmpty()
                    if (!response.isSuccessful) {
                        return@use ActionResponse(
                            success = false,
                            msg = "Request failed (${response.code})"
                        )
                    }
                    if (raw.isEmpty()) {
                        return@use ActionResponse(success = true, msg = "Action submitted.")
                    }
                    val obj = runCatching { JSONObject(raw) }.getOrNull()
                    if (obj != null) {
                        val msg = optNonEmptyString(obj, listOf("msg", "message", "error"))
                            ?: "Updated successfully."
                        val statusStr = obj.optString("status", "")
                        val ok = when {
                            obj.has("ok") -> obj.optBoolean("ok", true)
                            obj.has("success") -> obj.optBoolean("success", true)
                            statusStr.isNotEmpty() -> !statusStr.equals("error", ignoreCase = true) &&
                                !statusStr.equals("fail", ignoreCase = true)
                            obj.has("error") -> false
                            else -> true
                        }
                        ActionResponse(success = ok, msg = msg)
                    } else {
                        ActionResponse(success = true, msg = raw)
                    }
                }
            }
        }

    suspend fun checkYouTubeOEmbed(videoId: String): OEmbedResult = withContext(Dispatchers.IO) {
        try {
            val encodedWatch = URLEncoder.encode(
                "https://www.youtube.com/watch?v=$videoId",
                "UTF-8"
            )
            val url = "https://www.youtube.com/oembed?url=$encodedWatch&format=json"
            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            oEmbedClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext OEmbedResult(
                        valid = false,
                        errorMessage = "Video unavailable or embedding disabled (${response.code})"
                    )
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val author = json.optString("author_name", "").trim().ifEmpty { null }
                val title = json.optString("title", "").trim().ifEmpty { null }
                OEmbedResult(
                    valid = true,
                    authorName = author,
                    title = title
                )
            }
        } catch (e: Exception) {
            OEmbedResult(
                valid = false,
                errorMessage = e.message ?: "Timed out checking stream availability"
            )
        }
    }

    suspend fun fetchBloggerPosts(baseUrl: String): Result<List<BlogPost>> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = baseUrl.trim().trimEnd('/')
            val feedUrl = "$normalized/feeds/posts/default?alt=json&max-results=15"
            val request = Request.Builder()
                .url(feedUrl)
                .get()
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Blog feed unavailable (${response.code})")
                }
                val body = response.body?.string().orEmpty()
                val root = JSONObject(body)
                val feed = root.optJSONObject("feed") ?: return@use emptyList()
                val entries = feed.optJSONArray("entry") ?: return@use emptyList()

                val posts = mutableListOf<BlogPost>()
                for (i in 0 until entries.length()) {
                    val entry = entries.optJSONObject(i) ?: continue
                    val id = entry.optJSONObject("id")?.optString("\$t").orEmpty().ifBlank { "post_$i" }
                    val title = entry.optJSONObject("title")?.optString("\$t").orEmpty().ifBlank { "Arena Update" }
                    val publishedRaw = entry.optJSONObject("published")?.optString("\$t")
                        ?: entry.optJSONObject("updated")?.optString("\$t").orEmpty()
                    val htmlContent = entry.optJSONObject("content")?.optString("\$t")
                        ?: entry.optJSONObject("summary")?.optString("\$t").orEmpty()
                    val authorName = entry.optJSONArray("author")
                        ?.optJSONObject(0)
                        ?.optJSONObject("name")
                        ?.optString("\$t")
                        .orEmpty()
                        .ifBlank { "Arena Editorial" }

                    var link = normalized
                    val linksArr = entry.optJSONArray("link")
                    if (linksArr != null) {
                        for (j in 0 until linksArr.length()) {
                            val linkObj = linksArr.optJSONObject(j) ?: continue
                            if (linkObj.optString("rel") == "alternate") {
                                link = linkObj.optString("href", normalized)
                                break
                            }
                        }
                    }

                    val thumb = entry.optJSONObject("media\$thumbnail")?.optString("url")
                        ?.replace("/s72-c/", "/s640/")

                    val cleanText = HtmlCompat.fromHtml(htmlContent, HtmlCompat.FROM_HTML_MODE_LEGACY)
                        .toString()
                        .replace(Regex("\\s+"), " ")
                        .trim()
                    val snippet = if (cleanText.length > 100) {
                        cleanText.take(100).trimEnd() + "…"
                    } else {
                        cleanText
                    }

                    posts.add(
                        BlogPost(
                            id = id,
                            title = title,
                            publishedFormatted = formatBloggerDate(publishedRaw),
                            snippet = snippet,
                            htmlContent = htmlContent,
                            link = link,
                            thumbnailUrl = thumb,
                            authorName = authorName
                        )
                    )
                }
                posts
            }
        }
    }

    private fun formatBloggerDate(iso: String): String {
        if (iso.isBlank()) return "Latest Update"
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = parser.parse(iso)
                if (date != null) {
                    val out = SimpleDateFormat("MMM dd, yyyy", Locale.US)
                    return out.format(date)
                }
            } catch (_: Exception) {
            }
        }
        return iso.take(10)
    }
}
