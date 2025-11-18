package za.co.taskmaster.data.sync

import android.content.Context
import android.content.Intent
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import za.co.taskmaster.data.local.AppDatabase
import za.co.taskmaster.data.local.TaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskSyncWorker(appContext: Context, params: WorkerParameters): CoroutineWorker(appContext, params) {

    private val db = AppDatabase.getInstance(appContext)
    private val dao = db.taskDao()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val unsynced = dao.getUnsynced()
            if (unsynced.isEmpty()) return@withContext Result.success()

            // TODO: Replace with real network push to backend (Retrofit)
            // For now, simulate success for each task
            unsynced.forEach { task ->
                // simulate push success
                dao.setSynced(task.id, true)
            }

            // broadcast success
            val intent = Intent("TASK_SYNC_SUCCESS")
            LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(intent)

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
