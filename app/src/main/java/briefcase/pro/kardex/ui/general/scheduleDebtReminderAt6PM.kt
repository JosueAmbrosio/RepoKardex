package briefcase.pro.kardex.ui.general

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

fun scheduleDebtReminderAt6PM(context: Context) {
    val now = Calendar.getInstance()
    val dueTime = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 6)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    if (now.after(dueTime)) {
        dueTime.add(Calendar.DAY_OF_MONTH, 1)
    }

    val initialDelay = dueTime.timeInMillis - now.timeInMillis

    val workRequest = PeriodicWorkRequestBuilder<DebtReminderWorker>(24, TimeUnit.HOURS)
        .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
        .build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "debt_reminder_6am",
        ExistingPeriodicWorkPolicy.KEEP,
        workRequest
    )
}
