package com.example.photorecovery.data.model


import android.net.Uri

enum class FileType { IMAGE, VIDEO, FILE }

enum class Source { SYSTEM_TRASH, RECYCLE_BIN, THUMBNAIL, APP_CACHE, APP_BACKUP, HIDDEN }

data class RecoverableFile(
    val id: String,
    val name: String,
    val type: FileType,
    val source: Source,
    val size: Long,
    val lastModified: Long,      // ms
    val uri: Uri? = null,        // dùng cho SYSTEM_TRASH
    val path: String? = null,     // dùng cho các nguồn còn lại
    val dateTaken: Long? = null,
){
    val displayDate: Long get() = dateTaken ?: lastModified
}
