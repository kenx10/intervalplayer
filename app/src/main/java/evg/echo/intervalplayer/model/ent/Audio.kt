package evg.echo.intervalplayer.model.ent

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audio")
data class Audio(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val rownum: Int,
    val title: String,
    val album: String,
    val artist: String,
    val trackLength: Int,
    val path: String,
) {
    fun prettyLength(): String {
        return "${trackLength / 60}:${trackLength % 60}"
    }

    fun prettyName(): String {
        return "${artist}-${album}-${title}"
    }
}