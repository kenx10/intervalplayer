package evg.echo.intervalplayer.model.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import evg.echo.intervalplayer.model.ent.Config

@Dao
interface ConfigDao {
    @Query("SELECT * FROM config")
    suspend fun getAll(): List<Config>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(a: Config)

    @Delete
    suspend fun delete(a: Config)
}