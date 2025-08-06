package evg.echo.intervalplayer.ui.screens

import android.app.Application
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import evg.echo.intervalplayer.ui.widgets.AppBar
import evg.echo.intervalplayer.ui.widgets.TimeInputRow
import evg.echo.intervalplayer.vm.IntervalsVM

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    navController: NavHostController,
    intervalsVM: IntervalsVM = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory(LocalContext.current.applicationContext as Application)
    )
) {
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { AppBar(navController) },
        floatingActionButton = {},

        ) { innerPadding ->
        Box(
            modifier = Modifier.padding(innerPadding)
        ) {

            var prepareMin by intervalsVM.prepareMin
            var prepareSec by intervalsVM.prepareSec

            var activeMin by intervalsVM.activeMin
            var activeSec by intervalsVM.activeSec

            var restMin by intervalsVM.restMin
            var restSec by intervalsVM.restSec

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Подготовка:", style = MaterialTheme.typography.titleMedium)

                TimeInputRow(
                    minutes = prepareMin,
                    seconds = prepareSec,
                    onMinutesChange = { prepareMin = it },
                    onSecondsChange = { prepareSec = it },
                    modifier = Modifier
                )

                Text("Активная фаза:", style = MaterialTheme.typography.titleMedium)

                TimeInputRow(
                    minutes = activeMin,
                    seconds = activeSec,
                    onMinutesChange = { activeMin = it },
                    onSecondsChange = { activeSec = it },
                    modifier = Modifier
                )

                Text("Отдых:", style = MaterialTheme.typography.titleMedium)

                TimeInputRow(
                    minutes = restMin,
                    seconds = restSec,
                    onMinutesChange = { restMin = it },
                    onSecondsChange = { restSec = it },
                    modifier = Modifier
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        intervalsVM.setConfig(
                            prepareMin, prepareSec,
                            activeMin, activeSec,
                            restMin, restSec
                        ) {
                            Toast.makeText(context, "Установлено", Toast.LENGTH_LONG).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, Color(0xFF4CAF50)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = Color(0xFF4CAF50)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "Playlist",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Установить", fontWeight = FontWeight.Medium)
                }

                Spacer(modifier = Modifier.height(20.dp))

                FlowRow {

                    OutlinedButton(
                        onClick = {
                            prepareMin = 0
                            prepareSec = 20

                            activeMin = 3
                            activeSec = 0

                            restMin = 1
                            restSec = 0

                            intervalsVM.setConfig(
                                prepareMin, prepareSec,
                                activeMin, activeSec,
                                restMin, restSec
                            ) {
                                Toast.makeText(context, "Установлен бокс", Toast.LENGTH_LONG).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, Color(0xFF4CAF50)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = Color(0xFF4CAF50)
                        ),
                        modifier = Modifier
                            .height(56.dp)
                            .padding(8.dp)
                    ) {
                        Text("Бокс", fontWeight = FontWeight.Medium)
                    }



                    OutlinedButton(
                        onClick = {
                            prepareMin = 0
                            prepareSec = 20

                            activeMin = 3
                            activeSec = 0

                            restMin = 0
                            restSec = 30

                            intervalsVM.setConfig(
                                prepareMin, prepareSec,
                                activeMin, activeSec,
                                restMin, restSec
                            ) {
                                Toast.makeText(context, "Установлена вольная борьба", Toast.LENGTH_LONG).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, Color(0xFFFF9800)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = Color(0xFFFF9800)
                        ),
                        modifier = Modifier
                            .height(56.dp)
                            .padding(8.dp)
                    ) {
                        Text("Вольная борьба", fontWeight = FontWeight.Medium)
                    }




                    OutlinedButton(
                        onClick = {
                            prepareMin = 0
                            prepareSec = 20

                            activeMin = 5
                            activeSec = 0

                            restMin = 1
                            restSec = 0

                            intervalsVM.setConfig(
                                prepareMin, prepareSec,
                                activeMin, activeSec,
                                restMin, restSec
                            ) {
                                Toast.makeText(context, "Установлено ММА", Toast.LENGTH_LONG).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, Color(0xFFF44336)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = Color(0xFFF44336)
                        ),
                        modifier = Modifier
                            .height(56.dp)
                            .padding(8.dp)
                    ) {
                        Text("ММА", fontWeight = FontWeight.Medium)
                    }



                    OutlinedButton(
                        onClick = {
                            prepareMin = 1
                            prepareSec = 0

                            activeMin = 8
                            activeSec = 30

                            restMin = 1
                            restSec = 30

                            intervalsVM.setConfig(
                                prepareMin, prepareSec,
                                activeMin, activeSec,
                                restMin, restSec
                            ) {
                                Toast.makeText(context, "Установлена колка дров", Toast.LENGTH_LONG).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, Color(0xFF2196F3)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = Color(0xFF03A9F4)
                        ),
                        modifier = Modifier
                            .height(56.dp)
                            .padding(8.dp)
                    ) {
                        Text("Колоть дрова :)", fontWeight = FontWeight.Medium)
                    }
                }
            }

        }
    }
}