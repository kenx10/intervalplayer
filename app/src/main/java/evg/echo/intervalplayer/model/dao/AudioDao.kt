package evg.echo.intervalplayer.model.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import evg.echo.intervalplayer.model.ent.Audio

@Dao
interface AudioDao {
    @Query("SELECT * FROM audio ORDER BY rownum")
    suspend fun getAll(): List<Audio>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(a: Audio)

    @Delete
    suspend fun delete(a: Audio)
}