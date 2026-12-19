package com.movtery.zalithlauncher.music

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.DocumentsContract
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Müzik kaynağı seçenekleri */
enum class MusicSource {
    /** Launcher'ın kendi oynatıcısı (telefondaki seçilen klasörden çalar) */
    OWN,
    /** Başka bir müzik uygulamasını kontrol et (henüz eklenmedi) */
    APP
}

/**
 * Launcher içi basit müzik oynatıcısı (kendi oynatıcı yolu).
 *
 * - Kullanıcının seçtiği klasördeki ses dosyalarını sırayla çalar, liste bitince başa döner.
 * - Klasör erişimi Android'in klasör seçicisiyle (SAF) verilir, geniş depolama izni gerekmez.
 * - Minecraft başlatma altyapısıyla hiçbir bağlantısı yoktur.
 *
 * Durum bilgileri Compose tarafından doğrudan okunabilir.
 */
object LauncherMusicPlayer {
    private const val PREFS_NAME = "launcher_music"
    private const val KEY_SOURCE = "source"
    private const val KEY_TREE_URI = "tree_uri"
    private const val MAX_SCAN_DEPTH = 3
    private val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "aac", "ogg", "oga", "opus", "wav", "flac")

    private class Track(val uri: Uri, val title: String)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var appContext: Context? = null
    private var player: MediaPlayer? = null
    private var tracks: List<Track> = emptyList()
    private var currentIndex = -1
    private var consecutiveErrors = 0

    var source by mutableStateOf(MusicSource.OWN)
        private set
    var folderName by mutableStateOf<String?>(null)
        private set
    var currentTitle by mutableStateOf<String?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(false)
        private set
    /** Seçilen klasörde çalınabilir dosya bulunamadıysa true */
    var folderEmpty by mutableStateOf(false)
        private set

    private var initialized = false

    /** Kayıtlı seçimleri yükler. Birden fazla kez çağrılması zararsızdır. */
    fun init(context: Context) {
        if (initialized) return
        initialized = true
        appContext = context.applicationContext
        val prefs = prefs() ?: return
        source = runCatching {
            MusicSource.valueOf(prefs.getString(KEY_SOURCE, MusicSource.OWN.name) ?: MusicSource.OWN.name)
        }.getOrDefault(MusicSource.OWN)
        prefs.getString(KEY_TREE_URI, null)?.let { saved ->
            folderName = displayNameOf(Uri.parse(saved))
        }
    }

    fun selectSource(newSource: MusicSource) {
        source = newSource
        prefs()?.edit()?.putString(KEY_SOURCE, newSource.name)?.apply()
    }

    /** Kullanıcı klasör seçtiğinde çağrılır. Kalıcı erişim izni alır ve listeyi sıfırlar. */
    fun setFolder(treeUri: Uri) {
        val context = appContext ?: return
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        prefs()?.edit()?.putString(KEY_TREE_URI, treeUri.toString())?.apply()
        folderName = displayNameOf(treeUri)
        stop()
        tracks = emptyList()
        currentIndex = -1
        folderEmpty = false
        scope.launch { loadTracksAndPlay() }
    }

    /** Oynat/duraklat. Liste henüz yüklenmediyse önce klasörü tarar. */
    fun togglePlayPause() {
        val mp = player
        when {
            mp != null && isPlaying -> {
                runCatching { mp.pause() }
                isPlaying = false
            }
            mp != null && currentIndex >= 0 -> {
                runCatching { mp.start() }
                isPlaying = true
            }
            tracks.isNotEmpty() -> playIndex(if (currentIndex >= 0) currentIndex else 0)
            else -> scope.launch { loadTracksAndPlay() }
        }
    }

    fun next() {
        if (tracks.isEmpty()) return
        playIndex((currentIndex + 1).mod(tracks.size))
    }

    fun previous() {
        if (tracks.isEmpty()) return
        playIndex((currentIndex - 1).mod(tracks.size))
    }

    /** Oyun başlatılırken müziği duraklatmak için kullanılır */
    fun pause() {
        val mp = player ?: return
        if (isPlaying) {
            runCatching { mp.pause() }
            isPlaying = false
        }
    }

    private fun stop() {
        player?.let {
            runCatching { it.stop() }
            runCatching { it.release() }
        }
        player = null
        isPlaying = false
        currentTitle = null
    }

    private suspend fun loadTracksAndPlay() {
        val context = appContext ?: return
        val saved = prefs()?.getString(KEY_TREE_URI, null) ?: return
        isLoading = true
        val found = withContext(Dispatchers.IO) {
            runCatching { scanTracks(context, Uri.parse(saved)) }.getOrDefault(emptyList())
        }
        isLoading = false
        tracks = found
        folderEmpty = found.isEmpty()
        if (found.isNotEmpty()) playIndex(0)
    }

    private fun playIndex(index: Int) {
        val context = appContext ?: return
        val track = tracks.getOrNull(index) ?: return
        currentIndex = index
        currentTitle = track.title
        player?.let {
            runCatching { it.reset() }
            runCatching { it.release() }
        }
        player = null
        isPlaying = false

        val mp = MediaPlayer()
        player = mp
        runCatching {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            mp.setDataSource(context, track.uri)
            mp.setOnPreparedListener {
                consecutiveErrors = 0
                it.start()
                isPlaying = true
            }
            mp.setOnCompletionListener { next() }
            mp.setOnErrorListener { _, _, _ ->
                //Bozuk bir dosyada takılmamak için sıradakine geç, hepsi bozuksa dur
                consecutiveErrors++
                if (consecutiveErrors < tracks.size) next() else stop()
                true
            }
            mp.prepareAsync()
        }.onFailure {
            consecutiveErrors++
            if (consecutiveErrors < tracks.size) next() else stop()
        }
    }

    private fun scanTracks(context: Context, treeUri: Uri): List<Track> {
        val result = ArrayList<Track>()
        val rootId = DocumentsContract.getTreeDocumentId(treeUri)

        fun scan(parentId: String, depth: Int) {
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            )
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getString(0) ?: continue
                    val name = cursor.getString(1) ?: continue
                    val mime = cursor.getString(2) ?: ""
                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        if (depth < MAX_SCAN_DEPTH) scan(id, depth + 1)
                    } else {
                        val ext = name.substringAfterLast('.', "").lowercase()
                        if (mime.startsWith("audio/") || ext in AUDIO_EXTENSIONS) {
                            result.add(
                                Track(
                                    uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, id),
                                    title = name.substringBeforeLast('.')
                                )
                            )
                        }
                    }
                }
            }
        }

        scan(rootId, 0)
        return result.sortedBy { it.title.lowercase() }
    }

    /** Klasörün kullanıcıya gösterilecek adı (yolun son parçası) */
    private fun displayNameOf(treeUri: Uri): String {
        val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
            ?: return treeUri.lastPathSegment ?: ""
        return docId.substringAfterLast(':').substringAfterLast('/').ifEmpty { docId }
    }

    private fun prefs() = appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
