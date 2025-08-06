package evg.echo.intervalplayer.vm

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import evg.echo.intervalplayer.model.AppDB
import evg.echo.intervalplayer.model.ent.Config
import evg.echo.intervalplayer.model.ent.ConfigKey
import kotlinx.coroutines.launch

class IntervalsVM(application: Application) : AndroidViewModel(application) {
    private val appDB = AppDB.getDatabase(application.applicationContext)
    private val configDao = appDB.configDao()

    var prepareMin: MutableState<Int> = mutableIntStateOf(0)
    var prepareSec: MutableState<Int> = mutableIntStateOf(20)

    var activeMin: MutableState<Int> = mutableIntStateOf(3)
    var activeSec: MutableState<Int> = mutableIntStateOf(30)

    var restMin: MutableState<Int> = mutableIntStateOf(1)
    var restSec: MutableState<Int> = mutableIntStateOf(0)

    init {
        viewModelScope.launch {
            for (conf in configDao.getAll()) {
                when (conf.type) {
                    ConfigKey.PREPARE_MIN -> prepareMin.value = conf.value.toInt()
                    ConfigKey.PREPARE_SEC -> prepareSec.value = conf.value.toInt()
                    ConfigKey.ACTIVE_MIN -> activeMin.value = conf.value.toInt()
                    ConfigKey.ACTIVE_SEC -> activeSec.value = conf.value.toInt()
                    ConfigKey.REST_MIN -> restMin.value = conf.value.toInt()
                    ConfigKey.REST_SEC -> restSec.value = conf.value.toInt()
                }
            }
        }
    }


    fun setConfig(
        prepareMin: Int,
        prepareSec: Int,
        activeMin: Int,
        activeSec: Int,
        restMin: Int,
        restSec: Int,
        callback: () -> Unit
    ) {
        viewModelScope.launch {
            configDao.insert(Config(ConfigKey.PREPARE_MIN, prepareMin.toString()))
            configDao.insert(Config(ConfigKey.PREPARE_SEC, prepareSec.toString()))

            configDao.insert(Config(ConfigKey.ACTIVE_MIN, activeMin.toString()))
            configDao.insert(Config(ConfigKey.ACTIVE_SEC, activeSec.toString()))

            configDao.insert(Config(ConfigKey.REST_MIN, restMin.toString()))
            configDao.insert(Config(ConfigKey.REST_SEC, restSec.toString()))

            callback()
        }
    }
}