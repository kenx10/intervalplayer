package evg.echo.intervalplayer.model.ent

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ConfigKey {
    PREPARE_MIN, PREPARE_SEC,
    ACTIVE_MIN, ACTIVE_SEC,
    REST_MIN, REST_SEC
}

@Entity(tableName = "config")
data class Config(
    @PrimaryKey
    val type: ConfigKey,
    val value: String
)
