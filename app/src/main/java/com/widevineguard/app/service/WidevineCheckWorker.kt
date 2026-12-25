package com.widevineguard.app.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.widevineguard.app.data.CheckTrigger
import java.util.concurrent.TimeUnit

class WidevineCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val triggerName = inputData.getString(KEY_TRIGGER) ?: CheckTrigger.SCHEDULED.name
        val trigger = try {
            CheckTrigger.valueOf(triggerName)
        } catch (_: Throwable) {
            CheckTrigger.SCHEDULED
        }
        WidevineCheckRunner.runCheck(
            context = applicationContext,
            trigger = trigger,
            forceLog = trigger == CheckTrigger.BOOT
        )
        return Result.success()
    }

    companion object {
        private const val UNIQUE_PERIODIC_WORK = "widevine_periodic_monitor"
        private const val UNIQUE_BOOT_WORK = "widevine_boot_check"
        private const val KEY_TRIGGER = "trigger"

        fun syncSchedule(context: Context, intervalMinutes: Int) {
            val wm = WorkManager.getInstance(context)
            if (intervalMinutes <= 0) {
                wm.cancelUniqueWork(UNIQUE_PERIODIC_WORK)
                return
            }
            val safeMinutes = intervalMinutes.coerceAtLeast(15).toLong()
            val request = PeriodicWorkRequestBuilder<WidevineCheckWorker>(
                safeMinutes,
                TimeUnit.MINUTES
            )
                .setInputData(workDataOf(KEY_TRIGGER to CheckTrigger.SCHEDULED.name))
                .build()

            wm.enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC_WORK,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun enqueueBootCheck(context: Context) {
            val request = OneTimeWorkRequestBuilder<WidevineCheckWorker>()
                .setInitialDelay(25, TimeUnit.SECONDS) // Give TEE/DRM HAL time to initialize after boot
                .setInputData(workDataOf(KEY_TRIGGER to CheckTrigger.BOOT.name))
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_BOOT_WORK,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
