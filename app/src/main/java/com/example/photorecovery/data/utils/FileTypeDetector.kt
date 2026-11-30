package com.example.photorecovery.data.utils

import com.example.photorecovery.data.model.FileType

import java.io.File

object FileTypeDetector {
    private val imageExt = setOf("jpg", "jpeg", "png", "webp", "gif", "heic", "heif", "bmp")
    private val videoExt = setOf("mp4", "mkv", "3gp", "mov", "avi", "webm", "m4v")
    private val heicBrands = setOf("heic", "heix", "mif1", "msf1")

    fun detect(file: File): FileType? {
        val ext = file.extension.lowercase()
        if (ext in imageExt) return FileType.IMAGE
        if (ext in videoExt) return FileType.VIDEO
        return detectByMagic(file)
    }

    fun detectByMagic(file: File): FileType? {
        val h = ByteArray(16)
        val n = try {
            file.inputStream().use { it.read(h) }
        } catch (e: Exception) {
            return null
        }
        if (n < 12) return null
        fun b(i: Int) = h[i].toInt() and 0xFF
        fun s(from: Int, to: Int) = String(h, from, to - from, Charsets.ISO_8859_1)
        return when {
            b(0) == 0xFF && b(1) == 0xD8 && b(2) == 0xFF -> FileType.IMAGE          // JPEG
            b(0) == 0x89 && s(1, 4) == "PNG" -> FileType.IMAGE
            s(0, 4) == "GIF8" -> FileType.IMAGE
            s(0, 4) == "RIFF" && s(8, 12) == "WEBP" -> FileType.IMAGE
            s(0, 4) == "RIFF" && s(8, 11) == "AVI" -> FileType.VIDEO
            s(4, 8) == "ftyp" -> if (s(8, 12) in heicBrands) FileType.IMAGE else FileType.VIDEO
            b(0) == 0x1A && b(1) == 0x45 && b(2) == 0xDF && b(3) == 0xA3 -> FileType.VIDEO // MKV/WebM
            else -> null
        }
    }
}