package josue.ambrosio.kardex.data.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import josue.ambrosio.kardex.data.models.Sale

@Dao
interface SaleDao {
    @Insert
    suspend fun insertSale(sale: Sale)

    @Query("SELECT * FROM Sale ORDER BY date DESC")
    fun getAllSales(): LiveData<List<Sale>>

    @Query("SELECT SUM(totalPrice) FROM Sale WHERE strftime('%Y-%m', date / 1000, 'unixepoch') = strftime('%Y-%m', :date / 1000, 'unixepoch')")
    fun getMonthlySalesTotal(date: Long): LiveData<Double>

    @Query("SELECT SUM(totalPrice) FROM Sale WHERE date BETWEEN :startTime AND :endTime")
    fun getTotalSales(startTime: Long, endTime: Long): Double
}
