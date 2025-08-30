package briefcase.pro.kardex.data.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import briefcase.pro.kardex.data.models.DebtHistory


@Dao
interface DebtHistoryDao {

    @Query("SELECT * FROM DebtHistory ORDER BY fhStart DESC")
    fun getAllDebtsHistory(): LiveData<List<DebtHistory>>

    @Query("DELETE FROM DebtHistory WHERE id = :debtId")
    suspend fun deleteDebtById(debtId: Int)

    @Insert
    suspend fun insert(debtHistory: DebtHistory)
}