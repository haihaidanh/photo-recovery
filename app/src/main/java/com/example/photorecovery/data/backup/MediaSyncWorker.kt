package com.example.photorecovery.data.backup


import android.content.Context
import android.provider.MediaStore
import androidx.work.*
import com.example.photorecovery.data.repository.BackupRepository
import java.util.concurrent.TimeUnit

class MediaSyncWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        BackupRepository(applicationContext).sync()
        schedule(applicationContext, ExistingWorkPolicy.APPEND_OR_REPLACE) // đăng ký lại trigger
        return Result.success()
    }

    companion object {
        private const val NAME = "media_sync"

        fun schedule(ctx: Context, policy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP) {
            val constraints = Constraints.Builder()
                .addContentUriTrigger(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true)
                .addContentUriTrigger(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true)
                .setTriggerContentUpdateDelay(2, TimeUnit.SECONDS)
                .setTriggerContentMaxDelay(10, TimeUnit.SECONDS)
                .build()
            val req = OneTimeWorkRequestBuilder<MediaSyncWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(ctx).enqueueUniqueWork(NAME, policy, req)
        }
    }
}