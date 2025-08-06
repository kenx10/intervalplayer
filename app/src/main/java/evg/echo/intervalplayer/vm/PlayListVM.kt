package evg.echo.intervalplayer.vm

import android.annotation.SuppressLint
import android.app.Application
import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import evg.echo.intervalplayer.model.AppDB
import evg.echo.intervalplayer.model.ent.Audio
import kotlinx.coroutines.launch
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import kotlin.io.path.Path
import kotlin.io.path.deleteExisting
import kotlin.io.path.exists


class PlayListVM(application: Application) : AndroidViewModel(application) {
    private val appDB = AppDB.getDatabase(application.applicationContext)

    private val _audioList = mutableStateListOf<Audio>()
    val audioList get() = _audioList

    var isLoading by mutableStateOf(false)
        private set

    init {
        loadList()
    }

    fun loadList() {
        if (isLoading) return

        isLoading = true
        viewModelScope.launch {
            _audioList.clear()
            _audioList.addAll(appDB.audioDao().getAll())
            isLoading = false
        }
    }

    @SuppressLint("Range")
    fun addFilesToList(
        context: Context,
        contentResolver: ContentResolver,
        cashDir: File,
        uris: List<Uri>,
    ) {
        var rn = _audioList.size + 1

        viewModelScope.launch {
            uris.forEach { uri ->
                val mimeType = contentResolver.getType(uri)
                println(mimeType)

                if(null != mimeType && mimeType.startsWith("audio/")) {
                    val file = copyFileToInternalStorage(
                        contentResolver,
                        cashDir,
                        uri,
                        "${UUID.randomUUID()}.mp3"
                    )

                    val audioFile = AudioFileIO.read(file)
                    val tag = audioFile.tag

                    val title = tag.getFirst(FieldKey.TITLE)
                    val duration = audioFile.audioHeader.trackLength // в секундах

                    val album = tag.getFirst(FieldKey.ALBUM)
                    val artist = tag.getFirst(FieldKey.ARTIST)

                    // Также можно получить обложку:
                    val artwork = tag.firstArtwork
                    val coverImage = artwork?.binaryData // ByteArray?

                    appDB.audioDao().insert(
                        Audio(
                            rownum = rn++,
                            path = file?.toURI().toString(),
                            title = title,
                            artist = artist,
                            album = album,
                            trackLength = duration
                        )
                    )
                }
            }

            loadList()
        }
    }

    fun delete(audio: Audio?) {
        if (null == audio) return

        _audioList.remove(audio)
        viewModelScope.launch {
            val path = Path(audio.path)
            if (path.exists()) {
                path.deleteExisting()
            }

            appDB.audioDao().delete(audio)
        }
    }


    private fun copyFileToInternalStorage(
        contentResolver: ContentResolver,
        cashDir: File,
        uri: Uri,
        displayName: String,
    ): File? {
        val songs = File(cashDir, "songs")
        songs.mkdirs()

        val file = File(songs, displayName)
        try {
            contentResolver.openInputStream(uri).use { inputStream ->


                FileOutputStream(file).use { outputStream ->
                    if (inputStream != null) {
                        inputStream.copyToOutputStream(outputStream)
                        return file
                    }
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    @Throws(IOException::class)
    fun InputStream.copyToOutputStream(outputStream: OutputStream) {
        val buffer = ByteArray(8192) // 8KB буфер
        var bytesRead: Int
        while (read(buffer).also { bytesRead = it } != -1) {
            outputStream.write(buffer, 0, bytesRead)
        }
    }

}