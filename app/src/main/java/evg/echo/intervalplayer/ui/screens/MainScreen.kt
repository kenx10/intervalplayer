package evg.echo.intervalplayer.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import evg.echo.intervalplayer.domain.Action
import evg.echo.intervalplayer.domain.Phase
import evg.echo.intervalplayer.domain.State
import evg.echo.intervalplayer.services.TimerService
import evg.echo.intervalplayer.ui.Routes
import evg.echo.intervalplayer.ui.widgets.AppBar
import evg.echo.intervalplayer.ui.widgets.AutoScrollingText
import evg.echo.intervalplayer.utils.CommonUtil

@Composable
fun MainScreen(
    navController: NavHostController,
    timeLeft: Int,
    phase: Phase,
    state: State,
    currentTrackName: String,
    countLoops: Int,
) {
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { AppBar(navController) },
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.padding(2.dp),
                contentColor = MaterialTheme.colorScheme.onBackground,
                containerColor = Color(0xFF757575),
                onClick = {
                    navController.navigate(route = Routes.SETTINGS)
                },
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "",
                    modifier = Modifier
                        .padding(5.dp)
                        .size(50.dp)
                        .clip(CircleShape)
                )
            }
        },

        ) { innerPadding ->
        Box(
            modifier = Modifier.padding(innerPadding)
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(19.dp)
            ) {
                Text(CommonUtil.phaseToString(phase))
                Text(
                    CommonUtil.timeLeftToString(timeLeft),
                    fontSize = 120.sp,
                    color = colorByPhase(phase),
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))

                AutoScrollingText(text = currentTrackName, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))

                Text("Пройденых кругов: $countLoops")
                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val buttonSize = 90

                    Button(
                        onClick = {
                            ContextCompat.startForegroundService(
                                context,
                                Intent(context, TimerService::class.java).apply {
                                    putExtra("action", Action.PREV.toString())
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF757575)
                        ),
                        modifier = Modifier
                            .size(buttonSize.dp)
                            .padding(8.dp)
                            .align(Alignment.CenterVertically)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Button(
                        onClick = {
                            ContextCompat.startForegroundService(
                                context,
                                Intent(context, TimerService::class.java).apply {
                                    putExtra("action", Action.STOP.toString())
                                    putExtra("phase", Phase.ACTIVE.toString())
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF44336)
                        ),
                        modifier = Modifier
                            .size(buttonSize.dp)
                            .padding(8.dp)
                            .align(Alignment.CenterVertically)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (State.PLAYED == state) {
                        Button(
                            onClick = {
                                ContextCompat.startForegroundService(
                                    context,
                                    Intent(context, TimerService::class.java).apply {
                                        putExtra("action", Action.PAUSE.toString())
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF9800)
                            ),
                            modifier = Modifier
                                .size(buttonSize.dp)
                                .padding(8.dp)
                                .align(Alignment.CenterVertically)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = "",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                val intent = Intent(context, TimerService::class.java)
                                intent.putExtra("action", Action.PLAY.toString())
                                ContextCompat.startForegroundService(context, intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            ),
                            modifier = Modifier
                                .size(buttonSize.dp)
                                .padding(8.dp)
                                .align(Alignment.CenterVertically)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            ContextCompat.startForegroundService(
                                context,
                                Intent(context, TimerService::class.java).apply {
                                    putExtra("action", Action.NEXT.toString())
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF757575)
                        ),
                        modifier = Modifier
                            .size(buttonSize.dp)
                            .padding(8.dp)
                            .align(Alignment.CenterVertically)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                PlaylistButton {
                    navController.navigate(route = Routes.PLAYLIST)
                }
            }
        }
    }
}

@Composable
fun colorByPhase(phase: Phase): Color {
    return when (phase) {
        Phase.PREPARE -> Color(0xFF757575)
        Phase.ACTIVE -> Color(0xFF4CAF50)
        Phase.REST -> Color(0xFF03A9F4)
    }
}

@Composable
fun PlaylistButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, Color(0xFF4CAF50)), // зелёная обводка
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.background, // фон
            contentColor = Color(0xFF4CAF50) // цвет иконки и текста
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(8.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
            contentDescription = "Playlist",
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Плейлист", fontWeight = FontWeight.Medium)
    }
}




