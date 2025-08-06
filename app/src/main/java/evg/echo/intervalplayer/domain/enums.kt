package evg.echo.intervalplayer.domain

enum class Phase {
    PREPARE, ACTIVE, REST;

    fun next(): Phase {
        return when (this) {
            PREPARE -> ACTIVE
            ACTIVE -> REST
            REST -> ACTIVE
        }
    }
}

enum class Action {
    PREV, STOP, PLAY, PAUSE, NEXT, UPDATE_LIST
}

enum class State {
    STOPPED, PLAYED, PAUSED
}