package evg.echo.intervalplayer.services

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import evg.echo.intervalplayer.R
import evg.echo.intervalplayer.domain.Action
import evg.echo.intervalplayer.domain.Phase
import evg.echo.intervalplayer.domain.State
import evg.echo.intervalplayer.model.AppDB
import evg.echo.intervalplayer.model.ent.Audio
import evg.echo.intervalplayer.model.ent.ConfigKey
import evg.echo.intervalplayer.ui.MainActivity
import evg.echo.intervalplayer.utils.CommonUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kotlin.math.sqrt
import kotlin.properties.Delegates


class TimerService : Service() {
    // private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val signalSeconds = 10
    private val fadeOutSeconds = 10
    private val fadeInSeconds = 1

    private lateinit var _exoPlayer: ExoPlayer
    private lateinit var _systemExoPlayer: ExoPlayer

    private val notificationId = 1
    private val channelId = "TimerChannel"

    private var timer: CountDownTimer? = null
    private var state by Delegates.observable(State.STOPPED) { property, oldValue, newValue ->
        println("${property.name} changed from $oldValue to $newValue")

        if (State.PLAYED == newValue && State.PLAYED != oldValue
            && Phase.ACTIVE == phase
        ) {
            // play
            if (Player.STATE_READY != _exoPlayer.playbackState) {
                setMediaItems()
            }

            _exoPlayer.play()
        }

        if (State.STOPPED == newValue) {
            _exoPlayer.stop()
        }

        if (State.PAUSED == newValue) {
            _exoPlayer.pause()
        }

    }
    private var phase = Phase.PREPARE
    private var secondsLeft: Int = 0
    private var currentTrackName: String = ""
    private var countLoops: Int = 0

    private var prepareTotalSec: Int = 0
    private var activeTotalSec: Int = 0
    private var restTotalSec: Int = 0

    private var audioList = mutableListOf<Audio>()

    fun loadTiming() {
        val appDB = AppDB.getDatabase(applicationContext)

        runBlocking {
            var prepareMin = 0
            var prepareSec = 0

            var activeMin = 0
            var activeSec = 0

            var restMin = 0
            var restSec = 0

            appDB.configDao().getAll().forEach {
                when (it.type) {
                    ConfigKey.PREPARE_MIN -> prepareMin = it.value.toInt()
                    ConfigKey.PREPARE_SEC -> prepareSec = it.value.toInt()
                    ConfigKey.ACTIVE_MIN -> activeMin = it.value.toInt()
                    ConfigKey.ACTIVE_SEC -> activeSec = it.value.toInt()
                    ConfigKey.REST_MIN -> restMin = it.value.toInt()
                    ConfigKey.REST_SEC -> restSec = it.value.toInt()
                }
            }

            prepareTotalSec = 60 * prepareMin + prepareSec
            activeTotalSec = 60 * activeMin + activeSec
            restTotalSec = 60 * restMin + restSec

            if (0 == prepareTotalSec)
                prepareTotalSec = 20

            if (0 == activeTotalSec)
                activeTotalSec = 60 * 3

            if (0 == restTotalSec)
                restTotalSec = 60


            secondsLeft = secondsByPhase()

            audioList.addAll(appDB.audioDao().getAll())

            // -------------
            setMediaItems()
        }
    }

    private fun secondsByPhase(): Int {
        return when (phase) {
            Phase.PREPARE -> prepareTotalSec
            Phase.ACTIVE -> activeTotalSec
            Phase.REST -> restTotalSec
        }
    }

    private fun sendIntent() {
        val intent = Intent("TIMER_UPDATE")
        intent.putExtra("time", secondsLeft)
        intent.putExtra("total", secondsByPhase())
        intent.putExtra("phase", phase.toString())
        intent.putExtra("state", state.toString())
        intent.putExtra("currentTrackName", currentTrackName)
        intent.putExtra("countLoops", countLoops)
        sendBroadcast(intent)
    }

    private fun setMediaItems() {
        val mediaItems = mutableListOf<MediaItem>().apply {
            audioList.forEach {
                add(
                    MediaItem.Builder()
                        .setUri(it.path)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(it.title)
                                .setArtist(it.artist)
                                .setAlbumTitle(it.album)
                                .build()
                        )
                        .build()
                )
            }
        }

        _exoPlayer.setMediaItems(mediaItems)
        _exoPlayer.prepare()
    }

    private fun setMediaItemsSystem() {
        _systemExoPlayer.setMediaItem(
            MediaItem.Builder()
                .setUri(
                    Uri.Builder()
                        .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
                        .authority(applicationContext.packageName)
                        .path(R.raw.signal10sec.toString())
                        .build()
                )
                .build()
        )
        _systemExoPlayer.prepare()
    }

    /*******************************************/

    // BroadcastReceiver для обработки действия кнопки "Закрыть"
    private val stopReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Action.STOP.name) {
                Log.d("MyForegroundService", "Получена команда остановки сервиса")

                stopTimer()
            }
        }
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onCreate() {
        super.onCreate()

        ContextCompat.registerReceiver(
            applicationContext,
            stopReceiver, IntentFilter(Action.STOP.name), ContextCompat.RECEIVER_EXPORTED
        )

        createNotificationChannel()

        // system
        _systemExoPlayer = ExoPlayer.Builder(applicationContext).build()

        // music
        _exoPlayer = ExoPlayer.Builder(applicationContext).build()
        _exoPlayer.repeatMode = Player.REPEAT_MODE_ALL
        _exoPlayer.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentTrackName = ""
                if (null != mediaItem?.mediaMetadata?.title) {
                    currentTrackName =
                        "${mediaItem.mediaMetadata.artist} - ${mediaItem.mediaMetadata.albumTitle} - ${mediaItem.mediaMetadata.title}"
                }
            }
        })

        loadTiming()
    }

    override fun onDestroy() {
        _systemExoPlayer.release()

        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (null != intent) {
            val action = Action.valueOf(intent.getStringExtra("action")!!)

            when (action) {
                Action.PLAY -> startTimer()
                Action.PAUSE -> pauseTimer()
                Action.STOP -> stopTimer()

                Action.PREV -> {
                    _exoPlayer.seekToPrevious()
                }

                Action.NEXT -> {
                    _exoPlayer.seekToNext()
                }

                Action.UPDATE_LIST -> {
                    loadTiming()
                }
            }
        }

        return START_NOT_STICKY
    }

    /*******************************************/

    @SuppressLint("ForegroundServiceType")
    private fun startTimer() {
        when (state) {
            State.PLAYED -> return
            State.STOPPED -> {
                phase = Phase.PREPARE
                secondsLeft = secondsByPhase()
            }

            State.PAUSED -> {
                //
            }
        }

        startForeground(notificationId, createNotification("Таймер запущен"))

        val totalSec = secondsByPhase()

        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000L * fadeInSeconds
            addUpdateListener {
                _exoPlayer.volume = it.animatedValue as Float
            }
        }.start()

        timer = object : CountDownTimer(secondsLeft * 1000L, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                secondsLeft = (millisUntilFinished / 1000).toInt()
                sendIntent()
                updateNotification(
                    "${CommonUtil.phaseToString(phase)} ${
                        CommonUtil.timeLeftToString(
                            secondsLeft
                        )
                    } из ${CommonUtil.timeLeftToString(totalSec)}"
                )

                if (Phase.ACTIVE == phase) {
                    if (signalSeconds == secondsLeft) {
                        setMediaItemsSystem()
                        _systemExoPlayer.play()
                    }

                    if (fadeOutSeconds == secondsLeft) {
                        ValueAnimator.ofFloat(1f, 0f).apply {
                            duration = 1000L * fadeOutSeconds
                            addUpdateListener {
                                val volAmp = it.animatedValue as Float
                                // нелинейное угасание звука
                                _exoPlayer.volume = sqrt(volAmp)
                            }
                        }.start()
                    }
                }
            }

            override fun onFinish() {
                state = State.PAUSED
                phase = phase.next()
                secondsLeft = secondsByPhase()
                if (Phase.REST == phase) {
                    countLoops++
                }

                startTimer()
            }
        }.start()

        state = State.PLAYED
    }

    private fun stopTimer() {
        if (State.STOPPED == state)
            return

        timer?.cancel()
        state = State.STOPPED

        phase = Phase.PREPARE
        secondsLeft = secondsByPhase()
        countLoops = 0

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()

        _exoPlayer.release()
        _systemExoPlayer.release()

        sendIntent()
    }

    private fun pauseTimer() {
        if (State.PAUSED == state)
            return

        timer?.cancel()
        state = State.PAUSED

        sendIntent()
    }

    /*******************************************/

    private fun updateNotification(contentText: String) {
        val notification = createNotification(contentText)
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(notificationId, notification)
    }

    private fun createNotification(contentText: String): Notification {
        // Создаем интент для открытия MainActivity
        val notificationIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        // Создаем PendingIntent
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent для действия кнопки "Закрыть"
        val stopIntent = Intent(Action.STOP.name)
        val stopPendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Таймер")
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .addAction(
                NotificationCompat.Action(
                    R.drawable.ic_launcher_foreground,
                    "Остановить",
                    stopPendingIntent
                )
            )
            .build()
    }


    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Timer Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}