package evg.echo.intervalplayer.ui.widgets

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import evg.echo.intervalplayer.R
import evg.echo.intervalplayer.ui.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    navController: NavHostController,
    text: String = stringResource(R.string.app_name),
    disableAbout: Boolean = false,
) {

    return TopAppBar(
        title = { Text(text) },
        actions = {
            if (!disableAbout) {
                IconButton(onClick = { navController.navigate(Routes.ABOUT) }) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = ""
                    )
                }
            }
        }
    )

}