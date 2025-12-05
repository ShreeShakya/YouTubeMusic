package com.example.youtubeaudioplayer.extractor

import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.DownloaderResponse
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class DownloaderImpl : Downloader() {
    private val client = OkHttpClient.Builder()
        .callTimeout(60, TimeUnit.SECONDS)
        .build()

    override fun execute(request: org.schabi.newpipe.extractor.downloader.DownloaderRequest): DownloaderResponse {
        val req = Request.Builder()
            .url(request.url)
            .get()
            .build()

        val res = client.newCall(req).execute()
        val bodyBytes = res.body?.bytes() ?: ByteArray(0)
        val headers = res.headers.toMultimap()
        return DownloaderResponse(request.url, res.code, headers, bodyBytes)
    }
}
