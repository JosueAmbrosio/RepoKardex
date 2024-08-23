package josue.ambrosio.kardex.data.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import josue.ambrosio.kardex.data.models.Invesment

@Dao
interface InvesmentDao {

    @Query("SELECT * FROM Invesment")
    fun getAllInvesments(): LiveData<List<Invesment>>

    @Query("SELECT SUM(invesment) FROM Invesment")
    suspend fun getTotalInvestmentAllTime(): Double

    @Query("SELECT SUM(Invesment) FROM Invesment WHERE fhInvesment BETWEEN :startTime AND :endTime")
    fun getTotalInvestment(startTime: Long, endTime: Long): Double

    @Insert
    suspend fun insert(invesment: Invesment)
}