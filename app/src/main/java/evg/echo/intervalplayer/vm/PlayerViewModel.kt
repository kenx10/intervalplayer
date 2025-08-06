package evg.echo.intervalplayer.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PlayerViewModel(context: Context) : ViewModel() {
    private val _exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()
    val exoPlayer: ExoPlayer get() = _exoPlayer

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying


    fun play(url: String) {
        viewModelScope.launch {
            if (Player.STATE_READY != _exoPlayer.playbackState) {
                val mediaItem = MediaItem.fromUri(url)
                _exoPlayer.setMediaItem(mediaItem)
                _exoPlayer.prepare()
            }

            _exoPlayer.play()
            _isPlaying.value = true
        }
    }

    fun pause() {
        viewModelScope.launch {
            _exoPlayer.pause()
            _isPlaying.value = false
        }
    }

    fun stop() {
        viewModelScope.launch {
            _exoPlayer.stop()
            _isPlaying.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        _exoPlayer.release()
    }
}