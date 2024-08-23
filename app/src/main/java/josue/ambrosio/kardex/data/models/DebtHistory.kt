package josue.ambrosio.kardex.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "DebtHistory")
data class DebtHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val debt: Debt,
    val amount: Double,
    val fhStart: Long = System.currentTimeMillis(),
    val action: String
)