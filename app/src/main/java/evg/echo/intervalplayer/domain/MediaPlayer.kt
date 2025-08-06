package evg.echo.intervalplayer.domain

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer


interface MediaPlayer {
    fun play(url: String)
    fun pause()
    fun stop()
    fun release()
    fun isPlaying(): Boolean
}

class ExoPlayerImpl(context: Context) : MediaPlayer {
    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()

    override fun play(url: String) {
        val mediaItem = MediaItem.fromUri(url)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.play()
    }

    override fun pause() {
        exoPlayer.pause()
    }

    override fun stop() {
        exoPlayer.stop()
    }

    override fun release() {
        exoPlayer.release()
    }

    override fun isPlaying(): Boolean = exoPlayer.isPlaying
}