package josue.ambrosio.kardex.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Debt")
data class Debt (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val lastName: String,
    val amount: Double,
    val fhStart: Long = System.currentTimeMillis(),
    val fhUpdate: Long = System.currentTimeMillis(),
    val fhEnd: Long = System.currentTimeMillis()
)
