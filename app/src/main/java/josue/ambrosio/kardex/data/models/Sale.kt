package josue.ambrosio.kardex.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Sale")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productName: String,
    val quantity: Int,
    val price: Double,
    val totalPrice: Double,
    val date: Long = System.currentTimeMillis()
)

