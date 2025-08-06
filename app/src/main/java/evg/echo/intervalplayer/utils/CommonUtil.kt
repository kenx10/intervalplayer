package evg.echo.intervalplayer.utils

import android.annotation.SuppressLint
import evg.echo.intervalplayer.domain.Phase

abstract class CommonUtil {
    companion object {
        fun phaseToString(phase: Phase): String {
            return when (phase) {
                Phase.PREPARE -> "Подготовка..."
                Phase.ACTIVE -> "Активная фаза"
                Phase.REST -> "Отдых"
            }
        }

        @SuppressLint("DefaultLocale")
        fun timeLeftToString(timeLeft: Int): String {
            val min = timeLeft / 60
            val sec = timeLeft % 60
            return String.format("%d:%02d", min, sec)
        }
    }
}