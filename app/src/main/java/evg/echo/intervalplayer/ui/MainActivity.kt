package evg.echo.intervalplayer.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import evg.echo.intervalplayer.domain.Phase
import evg.echo.intervalplayer.domain.State
import evg.echo.intervalplayer.ui.screens.AboutScreen
import evg.echo.intervalplayer.ui.screens.MainScreen
import evg.echo.intervalplayer.ui.screens.PlaylistScreen
import evg.echo.intervalplayer.ui.screens.SettingsScreen
import evg.echo.intervalplayer.ui.theme.IntervalPlayerTheme

object Routes {
    const val MAIN = "main"
    const val PLAYLIST = "playlist"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
}


class MainActivity : ComponentActivity() {
    private var timeLeft by mutableIntStateOf(0)
    private var phase: Phase by mutableStateOf(Phase.PREPARE)
    private var state: State by mutableStateOf(State.STOPPED)
    private var currentTrackName by mutableStateOf("")
    private var countLoops by mutableIntStateOf(0)

    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent) {
            timeLeft = intent.getIntExtra("time", 0)
            countLoops = intent.getIntExtra("countLoops", 0)
            phase = Phase.valueOf(intent.getStringExtra("phase")!!)
            state = State.valueOf(intent.getStringExtra("state")!!)
            currentTrackName = intent.getStringExtra("currentTrackName")!!
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ContextCompat.registerReceiver(
            applicationContext,
            timerReceiver, IntentFilter("TIMER_UPDATE"), ContextCompat.RECEIVER_EXPORTED
        )

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()

            IntervalPlayerTheme {
                NavHost(
                    navController, startDestination = Routes.MAIN
                ) {
                    composable(Routes.MAIN) {
                        MainScreen(
                            navController = navController,
                            timeLeft = timeLeft,
                            phase = phase,
                            state = state,
                            currentTrackName = if (Phase.ACTIVE == phase) currentTrackName else "",
                            countLoops = countLoops
                        )
                    }
                    composable(Routes.PLAYLIST) {
                        PlaylistScreen(
                            navController = navController,
                            contentResolver = contentResolver,
                            cashDir = cacheDir
                        )
                    }
                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            navController = navController
                        )
                    }
                    composable(Routes.ABOUT) {
                        AboutScreen(
                            navController = navController
                        )
                    }
                }
            }
        }
    }
}