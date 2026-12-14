package com.example.data

object ArenaConstants {
    val PK_DURATION_OPTIONS = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 15, 20, 30, 60, 120)
}

data class StreamItem(
    val id: String,
    val videoId: String,
    val channel: String,
    val votes: Int,
    val verified: Boolean,
    val durationMinutes: Int = 1,
    val approved: Boolean = true
)

data class QuotaInfo(
    val freeUsed: Int,
    val freeLimit: Int
) {
    val isFull: Boolean
        get() = freeLimit > 0 && freeUsed >= freeLimit

    val displayText: String
        get() = if (isFull) {
            "Free Limit Full - Upgrade Plan"
        } else {
            "Free Slots Open ($freeUsed/$freeLimit)"
        }
}

data class ArenaFeedPayload(
    val streams: List<StreamItem>,
    val pendingCount: Int = 0,
    val likes: Int,
    val watching: Int,
    val quota: QuotaInfo,
    val blogBaseUrl: String? = null,
    val adminUrl: String? = null,
    val whatsappUrl: String? = null,
    val facebookUrl: String? = null,
    val instagramUrl: String? = null
)

data class OEmbedResult(
    val valid: Boolean,
    val authorName: String? = null,
    val title: String? = null,
    val errorMessage: String? = null
)

data class ActionResponse(
    val success: Boolean,
    val msg: String
)

data class BlogPost(
    val id: String,
    val title: String,
    val publishedFormatted: String,
    val snippet: String,
    val htmlContent: String,
    val link: String,
    val thumbnailUrl: String?,
    val authorName: String
)

enum class BottomPolicyTab(val label: String) {
    CONTACT("Contact"),
    DISCLAIMER("Disclaimer"),
    PRIVACY("Privacy"),
    RULES("Rules"),
    FAQ("FAQ")
}
