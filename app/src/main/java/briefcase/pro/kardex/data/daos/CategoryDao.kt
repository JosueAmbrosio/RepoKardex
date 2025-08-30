package briefcase.pro.kardex.data.daos

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import briefcase.pro.kardex.data.models.Category

@Dao
interface CategoryDao {
    @Query("SELECT * FROM Category")
    fun getAllCategories(): LiveData<List<Category>>

    @Query("DELETE FROM Category WHERE id = :categoryId")
    suspend fun deleteCategory(categoryId: Int)

    @Insert
    suspend fun insert(category: Category)
}
