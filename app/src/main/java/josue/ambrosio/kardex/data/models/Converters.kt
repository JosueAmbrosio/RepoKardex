package josue.ambrosio.kardex.data.models

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {

    private val gson = Gson()

    @TypeConverter
    fun fromDebt(debt: Debt): String {
        return gson.toJson(debt)
    }

    @TypeConverter
    fun toDebt(debtString: String): Debt {
        return gson.fromJson(debtString, Debt::class.java)
    }
}
