package josue.ambrosio.kardex.data.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import josue.ambrosio.kardex.data.models.Debt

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
}
