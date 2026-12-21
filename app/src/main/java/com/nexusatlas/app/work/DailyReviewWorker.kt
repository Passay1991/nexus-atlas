package com.nexusatlas.app.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.nexusatlas.app.data.AuditEventEntity
import com.nexusatlas.app.data.NexusDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Best-effort local review. Android may defer periodic work due to battery,
 * Doze, standby buckets or device conditions. This worker does not promise
 * exact 24-hour execution and does not call external services.
 */
class DailyReviewWorker(context: Context, parameters: WorkerParameters) :
    CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result = try {
        val dao = NexusDatabase.get(applicationContext).dao()
        val leadCount = dao.observeLeadCount().first()
        val pendingApprovals = dao.observePendingApprovalCount().first()
        dao.insertAudit(
            AuditEventEntity(
                actor = "system",
                action = "DAILY_LOCAL_REVIEW",
                target = "growth",
                details = "Local operational snapshot: leads=$leadCount; pending_approvals=$pendingApprovals. Revenue, costs and conversion data are not configured."
            )
        )
        Result.success()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        Result.retry()
    }
}

object DailyReviewScheduler {
    private const val UNIQUE_WORK_NAME = "nexus-atlas-daily-local-review"

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<DailyReviewWorker>(24, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build()
            )
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
