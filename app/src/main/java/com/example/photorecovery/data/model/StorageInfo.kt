package com.example.photorecovery.data.model

data class StorageInfo(
    val total: Long,
    val used: Long,
    val free: Long
) {
    val usedPercent: Int
        get() = if (total > 0) ((used * 100) / total).toInt() else 0
}