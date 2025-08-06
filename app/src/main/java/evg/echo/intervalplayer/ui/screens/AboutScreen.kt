package evg.echo.intervalplayer.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import evg.echo.intervalplayer.ui.widgets.AppBar
import evg.echo.intervalplayer.vm.PlayListVM

@Composable
fun AboutScreen(
    navController: NavHostController,
    playListVM: PlayListVM = viewModel()
) {
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { AppBar(navController, disableAbout = true) },
        floatingActionButton = {},

        ) { innerPadding ->
        Box(
            modifier = Modifier.padding(innerPadding)
        ) {

            Text(
                modifier = Modifier.padding(17.dp),
                text = "Плеер для интервальных тренировок, например, работа с мешком в боксе"
            )

        }
    }
}