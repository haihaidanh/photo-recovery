package com.example.photorecovery.data.model

enum class ScanMode(val type: FileType) {
    IMAGE(FileType.IMAGE),
    VIDEO(FileType.VIDEO),
    FILE(FileType.FILE)
}