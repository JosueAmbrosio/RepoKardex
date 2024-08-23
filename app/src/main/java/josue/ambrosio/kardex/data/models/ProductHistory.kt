package josue.ambrosio.kardex.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ProductHistory")
data class ProductHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productName: String,
    val quantity: Int,
    val price: Double,
    val fhStart: Long = System.currentTimeMillis()
)
