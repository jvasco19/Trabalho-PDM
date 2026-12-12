package com.example.sobrazero.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.sobrazero.data.local.NotificationSettings
import com.example.sobrazero.data.repository.AuthRepository
import com.example.sobrazero.data.repository.PantryRepository


class ExpiryWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext

        if (!NotificationSettings.isEnabled(context))
            return Result.success()
        if (AuthRepository().currentUser() == null)
            return Result.success()

        val days = NotificationSettings.getDays(context)
        val items = PantryRepository(context).getAllOnce()
        val names = mutableListOf<String>()
        for (item in items) {
            val left = item.daysLeft()
            if (left >= 0 && left <= days)
                names.add(item.name)
        }

        if (names.isNotEmpty()){
            ExpiryNotifications.show(context, names)
        }

        return Result.success()
    }
}