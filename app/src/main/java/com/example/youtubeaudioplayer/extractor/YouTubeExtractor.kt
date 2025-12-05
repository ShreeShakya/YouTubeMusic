package com.example.youtubeaudioplayer.extractor

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.services.youtube.YoutubeService
import org.schabi.newpipe.extractor.stream.AudioStream
import org.schabi.newpipe.extractor.stream.StreamInfo

object YouTubeExtractor {

    suspend fun initIfNeeded() = withContext(Dispatchers.IO) {
        try {
            NewPipe.init(DownloaderImpl())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun extractAudioStreamUrl(videoIdOrUrl: String): String? = withContext(Dispatchers.IO) {
        try {
            val service = YoutubeService()
            val linkHandler = service.getStreamLinkHandler(videoIdOrUrl)

            val info: StreamInfo = StreamInfo.getInfo(linkHandler)
            val best: AudioStream? = info.audioStreams.maxByOrNull { it.bitrate }
            best?.url
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
