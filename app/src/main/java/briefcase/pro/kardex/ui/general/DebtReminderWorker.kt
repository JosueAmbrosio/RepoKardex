package briefcase.pro.kardex.ui.general

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import briefcase.pro.kardex.R
import briefcase.pro.kardex.data.AppDatabase

class DebtReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val debtDao = AppDatabase.getDatabase(context).debtDao()

    override suspend fun doWork(): Result {
        val debts = debtDao.getDebtsDueOrOverdue() // deudas hoy o atrasadas
        if (debts.isNotEmpty()) {
            val message = debts.joinToString("\n") { "${it.name} ${it.lastName}: S/${it.amount}" }
            showNotification("Cobranzas pendientes", message)
        }
        return Result.success()
    }

    @SuppressLint("NotificationPermission")
    private fun showNotification(title: String, message: String) {
        val channelId = "debt_channel"
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Cobranzas", NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_buy)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
