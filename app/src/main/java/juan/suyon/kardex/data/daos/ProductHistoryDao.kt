package juan.suyon.kardex.data.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import juan.suyon.kardex.data.models.ProductHistory

@Dao
interface ProductHistoryDao {

    @Query("SELECT * FROM ProductHistory ORDER BY fhStart DESC")
    fun getAllProductsHistory(): LiveData<List<ProductHistory>>

    @Query("DELETE FROM ProductHistory WHERE id = :productId")
    suspend fun deleteProductById(productId: Int)

    @Insert
    suspend fun insert(productHistory: ProductHistory)
}