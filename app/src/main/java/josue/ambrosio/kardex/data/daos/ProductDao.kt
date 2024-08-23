package josue.ambrosio.kardex.data.daos

import androidx.lifecycle.LiveData
import androidx.room.*
import josue.ambrosio.kardex.data.models.Product

@Dao
interface ProductDao {

    @Query("SELECT * FROM Product")
    fun getAllProducts(): LiveData<List<Product>>

    @Query("SELECT * FROM Product WHERE categoryId = :categoryId")
    fun getProductsByCategoryId(categoryId: Int): LiveData<List<Product>>

    @Query("DELETE FROM Product WHERE id = :productId")
    suspend fun deleteProductById(productId: Int)

    @Insert
    suspend fun insert(product: Product)

    @Update
    suspend fun update(product: Product)
}
