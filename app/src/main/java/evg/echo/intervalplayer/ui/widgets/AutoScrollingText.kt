package evg.echo.intervalplayer.ui.widgets

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

@Composable
fun AutoScrollingText(
    text: String,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 150.dp,
) {
    val density = LocalDensity.current
    val textWidth = remember { mutableFloatStateOf(0f) }
    val infiniteTransition = rememberInfiniteTransition()

    val offsetX = infiniteTransition.animateFloat(
        initialValue = textWidth.floatValue,
        targetValue = -textWidth.floatValue,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier = modifier
            .width(maxWidth)
            .clipToBounds() // Обрезаем текст за пределами Box
    ) {
        Text(
            text = text,
            maxLines = 1,
            onTextLayout = { textLayoutResult ->
                textWidth.floatValue = with(density) {
                    textLayoutResult.size.width.toDp().toPx()
                }
            },
            modifier = Modifier
                .offset { IntOffset(offsetX.value.toInt(), 0) }
        )
    }
}