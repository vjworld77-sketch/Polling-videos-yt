package com.example.data

object YouTubeUrlParser {

    private val RAW_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
    private val URL_ID_REGEX = Regex(
        "(?:youtube\\.com/(?:watch\\?(?:.*&)?v=|embed/|live/|shorts/|v/)|youtu\\.be/)([A-Za-z0-9_-]{11})",
        RegexOption.IGNORE_CASE
    )

    fun extractVideoId(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        if (RAW_ID_REGEX.matches(trimmed)) {
            return trimmed
        }
        val match = URL_ID_REGEX.find(trimmed)
        return match?.groupValues?.getOrNull(1)
    }
}
