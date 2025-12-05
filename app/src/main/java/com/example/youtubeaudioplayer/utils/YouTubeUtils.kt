package com.example.youtubeaudioplayer.utils

object YouTubeUtils {
    fun extractVideoId(url: String): String? {
        val patterns = listOf(
            "v=([A-Za-z0-9_-]{11})",
            "youtu\.be/([A-Za-z0-9_-]{11})",
            "embed/([A-Za-z0-9_-]{11})"
        )
        for (p in patterns) {
            val r = Regex(p)
            val m = r.find(url)
            if (m != null && m.groupValues.size > 1) return m.groupValues[1]
        }
        if (url.length == 11 && url.matches(Regex("[A-Za-z0-9_-]{11}"))) return url
        return null
    }
}
