package briefcase.pro.kardex.data.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import briefcase.pro.kardex.data.models.Debt

@Dao
interface DebtDao {
    @Query("SELECT * FROM Debt")
    fun getAllDebts(): LiveData<List<Debt>>

    @Query("SELECT SUM(amount) FROM Debt WHERE fhStart BETWEEN :startTime AND :endTime")
    fun getTotalDebt(startTime: Long, endTime: Long): Double

    @Query("DELETE FROM Debt WHERE id = :debtId")
    suspend fun deleteDebtById(debtId: Int)

    @Insert
    suspend fun insert(debt: Debt)

    @Update
    suspend fun update(debt: Debt)

    @Query("SELECT * FROM Debt WHERE id = :debtId LIMIT 1")
    suspend fun getDebtById(debtId: Int): Debt?

    @Query("SELECT * FROM Debt WHERE id = :debtId LIMIT 1")
    fun getDebtByIdLive(debtId: Int): LiveData<Debt>

    @Query("SELECT * FROM Debt WHERE nextPaymentDate BETWEEN :start AND :end")
    fun getDebtsToCollectToday(start: Long, end: Long): LiveData<List<Debt>>

    @Query("SELECT * FROM Debt WHERE nextPaymentDate < :start")
    fun getOverdueDebts(start: Long): LiveData<List<Debt>>

    @Query("SELECT * FROM Debt WHERE nextPaymentDate > :end")
    fun getUpcomingDebts(end: Long): LiveData<List<Debt>>

    @Query("SELECT * FROM Debt WHERE date(nextPaymentDate/1000, 'unixepoch') = date('now')")
    suspend fun getDebtsToCollectTodaySync(): List<Debt>

    @Query("SELECT * FROM Debt WHERE nextPaymentDate IS NOT NULL AND nextPaymentDate <= strftime('%s','now')*1000")
    suspend fun getDebtsDueOrOverdue(): List<Debt>
}
