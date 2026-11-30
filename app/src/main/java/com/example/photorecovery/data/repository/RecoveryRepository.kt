package com.example.photorecovery.data.repository

import android.app.PendingIntent
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.SystemClock
import android.provider.MediaStore
import android.util.Log
import android.webkit.MimeTypeMap
import com.example.photorecovery.data.model.FileType
import com.example.photorecovery.data.model.RecoverableFile
import com.example.photorecovery.data.model.ScanMode
import com.example.photorecovery.data.model.Source
import com.example.photorecovery.data.utils.FileTypeDetector
import com.example.photorecovery.data.utils.MediaDateReader
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecoveryRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backup: BackupRepository
) {
    private val TAG = "RecoveryScan"
    private val resolver = context.contentResolver
    private val root: File = Environment.getExternalStorageDirectory()
    private val binKeywords = listOf("trash", "recycle", "dustbin", "garbage")
    private val trashedPrefix = Regex("^\\.trashed-\\d+-")

    /** Chỉ chạy các nguồn phù hợp với mode; nguồn nào xong thì emit nguồn đó. */
    fun scan(mode: ScanMode): Flow<List<RecoverableFile>> {
        Log.d(TAG, "scan start, mode=$mode, allFilesAccess=${hasAllFilesAccess()}, rootReadable=${root.canRead()}")
        val sources = buildList<Flow<List<RecoverableFile>>> {
            add(source("SYSTEM_TRASH") { scanSystemTrash(mode) })
            if (mode == ScanMode.IMAGE) add(source("THUMBNAIL") { scanThumbnails() })
            add(source("STORAGE") { scanStorage(mode) })
            add(source("HIDDEN") { scanHidden(mode) })
            if (mode != ScanMode.FILE) add(source("BACKUP") { backup.listDeleted(mode.type) })
        }
        return merge(*sources.toTypedArray()).flowOn(Dispatchers.IO)
    }

    private fun source(name: String, block: () -> List<RecoverableFile>) = flow {
        val t = SystemClock.elapsedRealtime()
        val list = try {
            block()
        } catch (e: Exception) {
            Log.e(TAG, "[$name] FAILED: ${e.message}", e)
            emptyList()
        }
        Log.d(TAG, "[$name] ${list.size} files in ${SystemClock.elapsedRealtime() - t}ms")
        emit(list)
    }

    private fun hasAllFilesAccess() =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()

    /** IMAGE/VIDEO: dò theo nội dung. FILE: theo đuôi file. */
    private fun detect(f: File, mode: ScanMode): FileType? = when (mode) {
        ScanMode.FILE -> FileType.FILE.takeIf { f.extension.lowercase() in DOC_EXT }
        else -> FileTypeDetector.detect(f)?.takeIf { it == mode.type }
    }

    private fun minSize(mode: ScanMode) = if (mode == ScanMode.FILE) 1024L else MIN_SIZE

    // ---------- 1. Thùng rác MediaStore (API 30+) ----------
    private fun scanSystemTrash(mode: ScanMode): List<RecoverableFile> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return emptyList()
        val args = Bundle().apply {
            putInt(MediaStore.QUERY_ARG_MATCH_TRASHED, MediaStore.MATCH_ONLY)
            if (mode == ScanMode.FILE) {
                // loại ảnh(1) / audio(2) / video(3) -> chỉ còn file khác
                putString(
                    ContentResolver.QUERY_ARG_SQL_SELECTION,
                    "${MediaStore.Files.FileColumns.MEDIA_TYPE} NOT IN (?,?,?)"
                )
                putStringArray(
                    ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS,
                    arrayOf("1", "2", "3")
                )
            }
        }
        val base = when (mode) {
            ScanMode.IMAGE -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            ScanMode.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            ScanMode.FILE -> MediaStore.Files.getContentUri("external")
        }
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_MODIFIED,
            MediaStore.MediaColumns.DATE_TAKEN
        )
        val type = mode.type
        val out = mutableListOf<RecoverableFile>()
        resolver.query(base, projection, args, null)?.use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                out += RecoverableFile(
                    id = "TRASH:${type.name}:$id",
                    name = (c.getString(1) ?: "unknown").replace(trashedPrefix, ""),
                    type = type,
                    source = Source.SYSTEM_TRASH,
                    size = c.getLong(2),
                    lastModified = c.getLong(3) * 1000,
                    dateTaken = c.getLong(4).takeIf { it > 0 },
                    uri = ContentUris.withAppendedId(base, id)
                )
            }
        }
        return out
    }

    // ---------- 2 + 3. Recycle bin của hãng + file không đuôi (cache) ----------
    private fun scanStorage(mode: ScanMode): List<RecoverableFile> {
        val out = mutableListOf<RecoverableFile>()
        val min = minSize(mode)
        root.walkTopDown()
            .onEnter { !isBlocked(it) }
            .filter { it.isFile }
            .forEach { f ->
                val inBin = isInRecycleBin(f)
                if (!inBin && f.extension.isNotEmpty()) return@forEach
                if (f.length() < min) return@forEach
                val type = detect(f, mode) ?: return@forEach
                out += f.toItem(if (inBin) Source.RECYCLE_BIN else Source.APP_CACHE, type)
            }
        return out
    }

    private fun isBlocked(dir: File): Boolean {
        val p = dir.absolutePath
        return p.endsWith("/Android/data") || p.endsWith("/Android/obb")
    }

    private fun isInRecycleBin(f: File): Boolean {
        val rel = f.parentFile?.relativeToOrNull(root)?.path ?: return false
        return rel.split(File.separatorChar).any { seg ->
            val s = seg.lowercase()
            s == "lost.dir" || binKeywords.any { s.contains(it) }
        }
    }

    // ---------- 4. Thumbnail mồ côi + carve .thumbdata (chỉ mode IMAGE) ----------
    private fun scanThumbnails(): List<RecoverableFile> {
        val live = liveMediaIds()
        val out = mutableListOf<RecoverableFile>()
        listOf("Pictures", "DCIM", "Movies")
            .map { File(root, "$it/.thumbnails") }
            .filter { it.isDirectory }
            .forEach { dir ->
                dir.listFiles().orEmpty().forEach { f ->
                    when {
                        !f.isFile -> Unit
                        f.name.contains("thumbdata") -> out += carveJpegs(f)
                        else -> {
                            val id = f.nameWithoutExtension.toLongOrNull()
                            if (id != null && id !in live && FileTypeDetector.detect(f) == FileType.IMAGE) {
                                out += f.toItem(Source.THUMBNAIL, FileType.IMAGE)
                            }
                        }
                    }
                }
            }
        return out
    }

    private fun liveMediaIds(): Set<Long> {
        val ids = HashSet<Long>()
        listOf(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        ).forEach { uri ->
            resolver.query(uri, arrayOf(MediaStore.MediaColumns._ID), null, null, null)?.use { c ->
                while (c.moveToNext()) ids += c.getLong(0)
            }
        }
        return ids
    }

    private fun carveJpegs(src: File): List<RecoverableFile> {
        if (src.length() > 128L * 1024 * 1024) return emptyList()
        val bytes = src.readBytes()
        val ff = 0xFF.toByte()
        val d8 = 0xD8.toByte()
        val d9 = 0xD9.toByte()
        val starts = ArrayList<Int>()
        for (i in 0 until bytes.size - 3) {
            if (bytes[i] == ff && bytes[i + 1] == d8 && bytes[i + 2] == ff) starts += i
        }
        val outDir = File(context.cacheDir, "carved/${src.name}").apply { mkdirs() }
        return starts.mapIndexedNotNull { idx, s ->
            val limit = if (idx + 1 < starts.size) starts[idx + 1] else bytes.size
            var e = limit - 1
            while (e > s + 1 && !(bytes[e - 1] == ff && bytes[e] == d9)) e--
            if (e - s < 2048) return@mapIndexedNotNull null
            val f = File(outDir, "thumb_$idx.jpg")
            f.writeBytes(bytes.copyOfRange(s, e + 1))
            f.setLastModified(src.lastModified())
            f.toItem(Source.THUMBNAIL, FileType.IMAGE)
        }
    }

    // ---------- Khôi phục ----------
    /** SYSTEM_TRASH: trả PendingIntent để Activity launch (hệ thống hỏi xác nhận). */
    fun createTrashRestoreRequest(uris: List<Uri>): PendingIntent? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && uris.isNotEmpty())
            MediaStore.createTrashRequest(resolver, uris, false)
        else null

    /** Các nguồn còn lại: copy vào Pictures/Recovered, Movies/Recovered hoặc Documents/Recovered. */
    suspend fun restoreFile(item: RecoverableFile): Boolean = withContext(Dispatchers.IO) {
        val src = item.path?.let { File(it) } ?: return@withContext false
        if (!src.exists()) return@withContext false

        val (collection, folder, fallbackMime) = when (item.type) {
            FileType.IMAGE -> Triple(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                Environment.DIRECTORY_PICTURES, "image/jpeg"
            )
            FileType.VIDEO -> Triple(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                Environment.DIRECTORY_MOVIES, "video/mp4"
            )
            else -> Triple(
                MediaStore.Files.getContentUri("external"),
                Environment.DIRECTORY_DOCUMENTS, "application/octet-stream"
            )
        }
        val mime = MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(src.extension.lowercase()) ?: fallbackMime

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, item.name)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "$folder/Recovered")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values) ?: return@withContext false
        try {
            resolver.openOutputStream(uri)!!.use { out -> src.inputStream().use { it.copyTo(out) } }
            resolver.update(
                uri,
                ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) },
                null,
                null
            )
            if (item.source == Source.APP_BACKUP) src.delete()
            true
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            false
        }
    }

    private fun File.toItem(source: Source, type: FileType) = RecoverableFile(
        id = "${source.name}:$absolutePath",
        name = name.replace(trashedPrefix, ""),
        type = type,
        source = source,
        size = length(),
        lastModified = lastModified(),
        dateTaken = if (type == FileType.FILE) null else MediaDateReader.read(this, type),
        path = absolutePath
    )

    // ---------- 5. File bị gallery ẩn: thư mục bắt đầu bằng "." hoặc có .nomedia ----------
    private fun scanHidden(mode: ScanMode): List<RecoverableFile> {
        val out = mutableListOf<RecoverableFile>()
        val min = minSize(mode)

        fun walk(dir: File, hidden: Boolean) {
            if (isBlocked(dir)) return
            val children = dir.listFiles() ?: return
            val hiddenHere = hidden || children.any { it.name == ".nomedia" }
            for (c in children) {
                if (c.isDirectory) {
                    walk(c, hiddenHere || c.name.startsWith("."))
                    continue
                }
                if (c.name == ".nomedia") continue
                if (!(hiddenHere || c.name.startsWith("."))) continue
                if (c.extension.isEmpty()) continue
                if (c.length() < min) continue
                if (isInRecycleBin(c) || isInThumbDir(c)) continue
                val type = detect(c, mode) ?: continue
                out += c.toItem(Source.HIDDEN, type)
            }
        }

        walk(root, false)
        return out
    }

    private fun isInThumbDir(f: File): Boolean {
        val rel = f.parentFile?.relativeToOrNull(root)?.path ?: return false
        return rel.split(File.separatorChar).any { it == ".thumbnails" }
    }

    companion object {
        private const val MIN_SIZE = 10L * 1024
        private val DOC_EXT = setOf(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "txt", "csv", "rtf", "odt", "zip", "rar", "7z"
        )
    }
}