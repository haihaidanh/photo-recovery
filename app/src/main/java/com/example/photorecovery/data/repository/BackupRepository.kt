package com.example.photorecovery.data.repository



import android.content.Context
import android.net.Uri
import android.content.ContentUris
import android.provider.MediaStore
import com.example.photorecovery.data.model.RecoverableFile
import com.example.photorecovery.data.model.Source
import com.example.photorecovery.data.utils.FileTypeDetector

import java.io.File
import androidx.core.content.edit
import com.example.photorecovery.data.model.FileType
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mirror ảnh/video MỚI (thêm sau khi bật) vào bộ nhớ riêng của app.
 * File nào có bản mirror nhưng không còn trong MediaStore => đã bị xóa => khôi phục được.
 */
@Singleton
class BackupRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val resolver = context.contentResolver
    private val dir = File(context.filesDir, "media_backup").apply { mkdirs() }
    private val prefs = context.getSharedPreferences("media_backup", Context.MODE_PRIVATE)

    private data class Live(val uri: Uri, val name: String, val size: Long, val added: Long, val taken: Long)

    fun enable() {
        if (!prefs.contains(KEY_SINCE)) {
            prefs.edit { putLong(KEY_SINCE, System.currentTimeMillis() / 1000) }
        }
    }

    fun sync() {
        val since = prefs.getLong(KEY_SINCE, Long.MAX_VALUE)
        val live = queryLive()
        val mirrored = dir.listFiles().orEmpty().mapNotNull { idOf(it) }.toSet()

        live.forEach { (id, item) ->
            if (id !in mirrored && item.added >= since) copy(id, item)
        }
        trim(live.keys)
    }

    fun listDeleted(type: FileType): List<RecoverableFile> {
        val live = queryLive().keys
        return dir.listFiles().orEmpty().mapNotNull { f ->
            if (f.name.endsWith(".part")) return@mapNotNull null
            val id = idOf(f) ?: return@mapNotNull null
            if (id in live) return@mapNotNull null
            val detected = FileTypeDetector.detect(f) ?: return@mapNotNull null
            if (detected != type) return@mapNotNull null
            RecoverableFile(
                id = "BACKUP:${f.name}",
                name = f.name.substringAfter("__"),
                type = detected,
                source = Source.APP_BACKUP,
                size = f.length(),
                lastModified = f.lastModified(),
                path = f.absolutePath
            )
        }
    }

    private fun queryLive(): Map<Long, Live> {
        val out = HashMap<Long, Live>()
        listOf(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        ).forEach { base ->
            resolver.query(
                base,
                arrayOf(
                    MediaStore.MediaColumns._ID,
                    MediaStore.MediaColumns.DISPLAY_NAME,
                    MediaStore.MediaColumns.SIZE,
                    MediaStore.MediaColumns.DATE_ADDED,
                    MediaStore.MediaColumns.DATE_TAKEN,
                    MediaStore.MediaColumns.DATE_MODIFIED
                ),
                null, null, null
            )?.use { c ->
                while (c.moveToNext()) {
                    val id = c.getLong(0)
                    val taken = c.getLong(4).takeIf { it > 0 } ?: (c.getLong(5) * 1000)
                    out[id] = Live(ContentUris.withAppendedId(base, id), c.getString(1) ?: "unknown", c.getLong(2), c.getLong(3), taken)
                }
            }
        }
        return out
    }

    private fun copy(id: Long, item: Live) {
        if (item.size > MAX_FILE_BYTES) return
        val dst = File(dir, "${id}__${item.name}")
        val tmp = File(dir, dst.name + ".part")
        try {
            resolver.openInputStream(item.uri)?.use { i -> tmp.outputStream().use { i.copyTo(it) } }
            tmp.renameTo(dst)
            if (tmp.renameTo(dst)) dst.setLastModified(item.taken)
        } catch (e: Exception) {
            tmp.delete()
        }
    }

    /** Vượt dung lượng: xóa bản mirror của file còn tồn tại trước, sau đó tới file đã xóa (cũ nhất trước). */
    private fun trim(live: Set<Long>) {
        val files = dir.listFiles().orEmpty()
        var total = files.sumOf { it.length() }
        val ordered = files.sortedWith(compareBy({ idOf(it) !in live }, { it.lastModified() }))
        for (f in ordered) {
            if (total <= MAX_BACKUP_BYTES) break
            total -= f.length()
            f.delete()
        }
    }

    private fun idOf(f: File): Long? = f.name.substringBefore("__").toLongOrNull()

    companion object {
        private const val KEY_SINCE = "since"
        private const val MAX_FILE_BYTES = 500L * 1024 * 1024
        private const val MAX_BACKUP_BYTES = 2L * 1024 * 1024 * 1024
    }
}