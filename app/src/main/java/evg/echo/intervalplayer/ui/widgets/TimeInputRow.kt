package evg.echo.intervalplayer.ui.widgets


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun TimeInputRow(
    minutes: Int,
    seconds: Int,
    onMinutesChange: (Int) -> Unit,
    onSecondsChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    return Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    )
    {
        // Поле для минут
        RestrictedNumTextField(
            label = "Мин",
            value = minutes,
            onValueChange = onMinutesChange
        )

        // Двоеточие
        Text(
            text = ":",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Поле для секунд
        RestrictedNumTextField(
            label = "Сек",
            value = seconds,
            onValueChange = onSecondsChange
        )
    }
}

@Composable
fun RestrictedNumTextField(
    label:String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    OutlinedTextField(
        value = String.format("%02d", value),
        onValueChange = { newValue ->
            if (newValue.all { it.isDigit() }) {
                if (newValue.length <= 2) {
                    val num = newValue.toIntOrNull() ?: 0
                    onValueChange(if (num > 59) 59 else num)
                } else {
                    val num = newValue.substring(newValue.length - 2).toIntOrNull() ?: 0
                    if (num > 59) {
                        onValueChange(newValue.substring(newValue.length - 1).toIntOrNull() ?: 0)
                    } else {
                        onValueChange(num)
                    }
                }


            }
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .width(80.dp)
            .heightIn(min = 56.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    )
}


