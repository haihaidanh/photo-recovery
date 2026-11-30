package com.example.photorecovery.data.utils

import android.media.MediaMetadataRetriever
import androidx.exifinterface.media.ExifInterface
import com.example.photorecovery.data.model.FileType
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object MediaDateReader {

    fun read(file: File, type: FileType): Long? = when (type) {
        FileType.IMAGE -> exif(file)
        FileType.VIDEO -> video(file)
        FileType.FILE -> file.lastModified()
    }

    private fun exif(file: File): Long? = try {
        val e = ExifInterface(file.absolutePath)
        e.dateTimeOriginal ?: e.dateTimeDigitized ?: e.dateTime
    } catch (e: Exception) {
        null
    }

    private fun video(file: File): Long? {
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(file.absolutePath)
            val raw = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE) ?: return null
            // dạng "20240315T101530.000Z"
            SimpleDateFormat("yyyyMMdd'T'HHmmss", Locale.US)
                .apply { timeZone = TimeZone.getTimeZone("UTC") }
                .parse(raw.take(15))?.time
                ?.takeIf { it > 0 }
        } catch (e: Exception) {
            null
        } finally {
            runCatching { r.release() }
        }
    }
}