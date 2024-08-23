package josue.ambrosio.kardex.data.models

import androidx.room.*

@Entity(tableName = "Product")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String? = null,
    val price: Double,
    val amount: Int,
    val categoryId: Int,
    val fhStart: Long = System.currentTimeMillis(),
    val fhUpdate: Long = System.currentTimeMillis()
)
