package com.example.photorecovery.data.repository



import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import com.example.photorecovery.data.model.StorageInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class StorageRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun getInternalStorageInfo(): StorageInfo = withContext(Dispatchers.IO) {
        val ssm = context.getSystemService(Context.STORAGE_STATS_SERVICE) as StorageStatsManager
        val total = ssm.getTotalBytes(StorageManager.UUID_DEFAULT)
        val free = ssm.getFreeBytes(StorageManager.UUID_DEFAULT)
        StorageInfo(total = total, used = total - free, free = free)
    }
}