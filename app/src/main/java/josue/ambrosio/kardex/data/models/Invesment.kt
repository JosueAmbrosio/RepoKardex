package josue.ambrosio.kardex.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Invesment")
data class Invesment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invesment: Double,
    val fhInvesment: Long = System.currentTimeMillis()
)

