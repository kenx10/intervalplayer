package evg.echo.intervalplayer.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import evg.echo.intervalplayer.model.dao.AudioDao
import evg.echo.intervalplayer.model.dao.ConfigDao
import evg.echo.intervalplayer.model.ent.Audio
import evg.echo.intervalplayer.model.ent.Config
import evg.echo.intervalplayer.model.ent.ConfigKey

@Database(
    entities = [Audio::class, Config::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDB : RoomDatabase() {
    abstract fun audioDao(): AudioDao
    abstract fun configDao(): ConfigDao

    companion object {
        @Volatile
        private var INSTANCE: AppDB? = null

        fun getDatabase(context: Context): AppDB {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context,
                    AppDB::class.java,
                    "app_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    @TypeConverter
    fun fromConfigKey(key: ConfigKey): String {
        return key.name
    }

    @TypeConverter
    fun toConfigKey(key: String): ConfigKey {
        return ConfigKey.valueOf(key)
    }
}