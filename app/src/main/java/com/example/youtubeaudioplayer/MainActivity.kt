package com.example.youtubeaudioplayer

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.youtubeaudioplayer.extractor.YouTubeExtractor
import com.example.youtubeaudioplayer.service.AudioPlayerService
import com.example.youtubeaudioplayer.utils.YouTubeUtils
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnPlay.setOnClickListener {
            val url = etUrl.text.toString().trim()
            if (url.isEmpty()) {
                Toast.makeText(this, "Enter YouTube URL or ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                tvStatus.text = "Initializing..."
                YouTubeExtractor.initIfNeeded()
                tvStatus.text = "Extracting..."
                val vid = YouTubeUtils.extractVideoId(url) ?: url
                val audioUrl = YouTubeExtractor.extractAudioStreamUrl(vid)
                if (audioUrl != null) {
                    tvStatus.text = "Starting playback..."
                    val intent = Intent(this@MainActivity, AudioPlayerService::class.java)
                    intent.action = AudioPlayerService.ACTION_PLAY
                    intent.putExtra(AudioPlayerService.EXTRA_AUDIO_URL, audioUrl)
                    startService(intent)
                    tvStatus.text = "Playing (service started)"
                } else {
                    tvStatus.text = "Extraction failed"
                    Toast.makeText(this@MainActivity, "Failed to extract audio URL", Toast.LENGTH_LONG).show()
                }
            }
        }

        btnStop.setOnClickListener {
            val i = Intent(this, AudioPlayerService::class.java)
            i.action = AudioPlayerService.ACTION_STOP
            startService(i)
            tvStatus.text = "Stopped"
        }
    }
}
