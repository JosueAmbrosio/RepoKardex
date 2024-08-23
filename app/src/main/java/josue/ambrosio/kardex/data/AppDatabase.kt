package josue.ambrosio.kardex.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import josue.ambrosio.kardex.data.models.Category
import josue.ambrosio.kardex.data.models.Debt
import josue.ambrosio.kardex.data.models.Product
import josue.ambrosio.kardex.data.models.Sale
import josue.ambrosio.kardex.data.daos.CategoryDao
import josue.ambrosio.kardex.data.daos.DebtDao
import josue.ambrosio.kardex.data.daos.DebtHistoryDao
import josue.ambrosio.kardex.data.daos.InvesmentDao
import josue.ambrosio.kardex.data.daos.ProductDao
import josue.ambrosio.kardex.data.daos.ProductHistoryDao
import josue.ambrosio.kardex.data.daos.SaleDao
import josue.ambrosio.kardex.data.models.Converters
import josue.ambrosio.kardex.data.models.DebtHistory
import josue.ambrosio.kardex.data.models.Invesment
import josue.ambrosio.kardex.data.models.ProductHistory

@Database(entities = [Category::class, Product::class, Debt::class, Sale::class, Invesment::class, ProductHistory::class, DebtHistory::class], version = 3, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun debtDao(): DebtDao
    abstract fun saleDao(): SaleDao
    abstract fun invesmentDao(): InvesmentDao
    abstract fun productHistoryDao(): ProductHistoryDao
    abstract fun debtHistoryDao(): DebtHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kardex_database"
                )
                    .build()
                INSTANCE = instance
                instance
            }
        }

    }
}
