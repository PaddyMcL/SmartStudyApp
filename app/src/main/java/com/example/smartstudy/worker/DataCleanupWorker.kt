package com.example.smartstudy.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.smartstudy.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DataCleanupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Log.d("DataCleanupWorker", "Starting data cleanup...")

            val database = AppDatabase.getDatabase(applicationContext)
            val subjectDao = database.subjectDao()

            val subjects = subjectDao.getAllSubjects()
            subjects.collect { subjectList ->
                subjectList.forEach { subject ->
                    subjectDao.updateCardCount(subject.name)
                }
            }

            Log.d("DataCleanupWorker", "Data cleanup completed successfully")
            Result.success()
        } catch (e: Exception) {
            Log.e("DataCleanupWorker", "Error during cleanup: ${e.message}")
            Result.failure()
        }
    }
}