package com.example.data.curriculum

import java.net.URI

/**
 * Validates and normalizes YouTube lesson links before persisting to Firestore
 * or launching them via an external browser / YouTube app intent.
 */
object YouTubeLinkHelper {
    const val MAX_URL_LENGTH = 300

    private val ALLOWED_HOSTS = setOf(
        "youtube.com",
        "www.youtube.com",
        "m.youtube.com",
        "youtu.be"
    )

    private val STRICT_YOUTUBE_REGEX = Regex(
        "^https?://(www\\.|m\\.)?(youtube\\.com|youtu\\.be)/[^\\s]+$",
        RegexOption.IGNORE_CASE
    )

    private val SHORTHAND_PREFIX_REGEX = Regex(
        "^(www\\.|m\\.)?(youtube\\.com|youtu\\.be)/.+",
        RegexOption.IGNORE_CASE
    )

    /**
     * Trims input and prepends `https://` when an admin pastes a bare
     * `youtube.com/...` or `youtu.be/...` link without a scheme.
     */
    fun normalizeYouTubeUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (SHORTHAND_PREFIX_REGEX.matches(trimmed)) {
            "https://$trimmed"
        } else {
            trimmed
        }
    }

    /**
     * Strictly verifies that [url] is an `http`/`https` YouTube URL pointing to an
     * allowlisted YouTube host with a non-empty path and no userinfo/whitespace tricks.
     */
    fun isValidYouTubeUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val trimmed = url.trim()
        if (trimmed.length > MAX_URL_LENGTH) return false
        if (trimmed.any { it.isWhitespace() || it.isISOControl() }) return false
        if (!STRICT_YOUTUBE_REGEX.matches(trimmed)) return false

        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https" && scheme != "http") return false
        if (!uri.userInfo.isNullOrEmpty()) return false
        if (uri.port != -1) return false

        val host = uri.host?.lowercase() ?: return false
        if (host !in ALLOWED_HOSTS) return false

        val path = uri.rawPath.orEmpty()
        if (path.length <= 1 || !path.startsWith("/")) return false

        return true
    }

    /**
     * Extracts a YouTube video ID when present for compact display labels.
     */
    fun extractVideoId(url: String?): String? {
        if (!isValidYouTubeUrl(url)) return null
        val uri = runCatching { URI(url!!.trim()) }.getOrNull() ?: return null
        val host = uri.host?.lowercase().orEmpty()
        val pathSegments = uri.path.orEmpty().split("/").filter { it.isNotBlank() }

        if (host == "youtu.be") {
            return pathSegments.firstOrNull()?.takeIf { it.isNotBlank() }
        }
        if (pathSegments.firstOrNull() == "watch") {
            val queryPairs = uri.rawQuery.orEmpty().split("&")
            val vParam = queryPairs.firstOrNull { it.startsWith("v=") }?.removePrefix("v=")
            return vParam?.takeIf { it.isNotBlank() }
        }
        if (pathSegments.size >= 2 && pathSegments[0] in setOf("shorts", "live", "embed")) {
            return pathSegments[1].takeIf { it.isNotBlank() }
        }
        return null
    }

    /**
     * Returns a concise display string for UI badges and link previews.
     */
    fun displayLabel(url: String?): String {
        val videoId = extractVideoId(url)
        if (!videoId.isNullOrBlank()) {
            return "youtu.be/$videoId"
        }
        val uri = runCatching { URI(url.orEmpty().trim()) }.getOrNull()
        val host = uri?.host?.removePrefix("www.") ?: "youtube.com"
        return host
    }
}
