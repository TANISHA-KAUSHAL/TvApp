package com.example.tvapp

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class PlayerActivity : AppCompatActivity() {

    private lateinit var player: ExoPlayer
    private lateinit var playerView: PlayerView

    private lateinit var playPauseBtn: ImageButton
    private lateinit var replayBtn: ImageButton
    private lateinit var nextBtn: ImageButton
    private lateinit var prevBtn: ImageButton
    private lateinit var seekBar: SeekBar
    private lateinit var currentTimeText: TextView
    private lateinit var totalTimeText: TextView

    private val handler = Handler(Looper.getMainLooper())

    private val videoList = listOf(
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
    )

    private var currentIndex = 0

    private val updateProgressRunnable = object : Runnable {
        override fun run() {
            if (::player.isInitialized && player.isPlaying) {
                updateProgress()
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        playerView = findViewById(R.id.player_view)
        val thumbnail: ImageView = findViewById(R.id.video_thumbnail)

        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        // ✅ Initialize all buttons first
        setupControlButtons()

        // ✅ Play first video
        playVideo(currentIndex)

        // Player listener
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    thumbnail.visibility = View.GONE
                    playPauseBtn.setImageResource(R.drawable.lb_ic_pause)
                } else {
                    playPauseBtn.setImageResource(R.drawable.lb_ic_play)
                }
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) updateProgress()
                if (state == Player.STATE_ENDED) {
                    // Auto-play next video if exists
                    if (currentIndex < videoList.size - 1) {
                        currentIndex++
                        playVideo(currentIndex)
                    }
                }
            }
        })
    }

    private fun setupControlButtons() {
        playPauseBtn = playerView.findViewById(R.id.exo_play_pause)
        replayBtn = playerView.findViewById(R.id.exo_replay)
        nextBtn = playerView.findViewById(R.id.btn_next)
        prevBtn = playerView.findViewById(R.id.btn_prev)
        seekBar = playerView.findViewById(R.id.video_seekbar)
        currentTimeText = playerView.findViewById(R.id.current_time)
        totalTimeText = playerView.findViewById(R.id.total_time)

        // Play/Pause
        playPauseBtn.setOnClickListener {
            if (player.isPlaying) player.pause()
            else {
                if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
                player.play()
            }
        }

        // Replay
        replayBtn.setOnClickListener {
            player.seekTo(0)
            player.play()
        }

        // Next
        nextBtn.setOnClickListener {
            if (currentIndex < videoList.size - 1) {
                currentIndex++
                playVideo(currentIndex)
            }
            updateButtonStates()
        }

        // Previous
        prevBtn.setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                playVideo(currentIndex)
            }
            updateButtonStates()
        }

        // SeekBar
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser && player.duration > 0) {
                    val newPosition = player.duration * progress / 100
                    player.seekTo(newPosition)
                }
            }

            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        // Initialize button states
        updateButtonStates()

        handler.post(updateProgressRunnable)
    }

    private fun playVideo(index: Int) {
        val mediaItem = MediaItem.fromUri(videoList[index])
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
        updateButtonStates() // Enable/disable prev/next correctly
    }

    private fun updateButtonStates() {
        prevBtn.isEnabled = currentIndex > 0
        nextBtn.isEnabled = currentIndex < videoList.size - 1
    }

    private fun updateProgress() {
        val current = player.currentPosition
        val duration = player.duration

        currentTimeText.text = formatTime(current)
        totalTimeText.text = formatTime(duration)

        if (duration > 0) {
            seekBar.progress = ((current * 100) / duration).toInt()
        }
    }

    private fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }


    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateProgressRunnable)
    }


    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateProgressRunnable)
        player.release()
    }
}
