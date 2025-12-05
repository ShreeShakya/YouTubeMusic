package com.example.youtubeaudioplayer.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.support.v4.media.session.MediaSessionCompat
import androidx.core.app.NotificationCompat
import androidx.media.app.NotificationCompat.MediaStyle
import com.example.youtubeaudioplayer.MainActivity
import com.example.youtubeaudioplayer.R
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem

class AudioPlayerService : Service() {

    companion object {
        const val ACTION_PLAY = "action_play"
        const val ACTION_PAUSE = "action_pause"
        const val ACTION_STOP = "action_stop"
        const val EXTRA_AUDIO_URL = "extra_audio_url"
        const val NOTIF_CHANNEL_ID = "yt_audio_channel"
        const val NOTIF_ID = 1
    }

    private lateinit var player: ExoPlayer
    private lateinit var mediaSession: MediaSessionCompat
    private var currentUrl: String? = null

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build()
        mediaSession = MediaSessionCompat(this, "AudioPlayerService")
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        when (action) {
            ACTION_PLAY -> {
                val url = intent.getStringExtra(EXTRA_AUDIO_URL)
                url?.let { startPlayback(it) }
            }
            ACTION_PAUSE -> {
                player.pause()
                updateNotification()
            }
            ACTION_STOP -> {
                stopSelf()
            }
            else -> {
                intent?.getStringExtra(EXTRA_AUDIO_URL)?.let { startPlayback(it) }
            }
        }
        return START_STICKY
    }

    private fun startPlayback(url: String) {
        if (currentUrl == url && player.isPlaying) return
        currentUrl = url
        val mediaItem = MediaItem.fromUri(url)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()

        startForeground(NOTIF_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val playPauseAction = if (player.isPlaying) {
            NotificationCompat.Action(
                R.drawable.ic_pause,
                "Pause",
                getActionPendingIntent(ACTION_PAUSE)
            )
        } else {
            NotificationCompat.Action(
                R.drawable.ic_play,
                "Play",
                getActionPendingIntent(ACTION_PLAY)
            )
        }

        val stopAction = NotificationCompat.Action(
            R.drawable.ic_stop,
            "Stop",
            getActionPendingIntent(ACTION_STOP)
        )

        val activityIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, activityIntent, pendingIntentFlags()
        )

        val builder = NotificationCompat.Builder(this, NOTIF_CHANNEL_ID)
            .setContentTitle("YouTube Audio")
            .setContentText(if (player.isPlaying) "Playing" else "Paused")
            .setSmallIcon(R.drawable.ic_music)
            .setContentIntent(pendingIntent)
            .setOngoing(player.isPlaying)
            .setStyle(MediaStyle().setMediaSession(mediaSession.sessionToken))
            .addAction(playPauseAction)
            .addAction(stopAction)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        return builder.build()
    }

    private fun updateNotification() {
        val notif = buildNotification()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, notif)
    }

    private fun getActionPendingIntent(action: String): PendingIntent {
        val intent = Intent(this, AudioPlayerService::class.java)
        intent.action = action
        if (action == ACTION_PLAY) intent.putExtra(EXTRA_AUDIO_URL, currentUrl)
        return PendingIntent.getService(this, action.hashCode(), intent, pendingIntentFlags())
    }

    private fun pendingIntentFlags(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        else PendingIntent.FLAG_UPDATE_CURRENT
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val chan = NotificationChannel(NOTIF_CHANNEL_ID, "YouTube Audio", NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(chan)
        }
    }

    override fun onDestroy() {
        player.release()
        mediaSession.release()
        stopForeground(true)
        super.onDestroy()
    }

    override fun onBind(p0: Intent?): IBinder? = null
}
