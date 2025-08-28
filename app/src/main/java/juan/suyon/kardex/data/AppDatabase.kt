package juan.suyon.kardex.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import juan.suyon.kardex.data.models.Category
import juan.suyon.kardex.data.models.Debt
import juan.suyon.kardex.data.models.Product
import juan.suyon.kardex.data.models.Sale
import juan.suyon.kardex.data.daos.CategoryDao
import juan.suyon.kardex.data.daos.DebtDao
import juan.suyon.kardex.data.daos.DebtHistoryDao
import juan.suyon.kardex.data.daos.InvesmentDao
import juan.suyon.kardex.data.daos.ProductDao
import juan.suyon.kardex.data.daos.ProductHistoryDao
import juan.suyon.kardex.data.daos.SaleDao
import juan.suyon.kardex.data.models.Converters
import juan.suyon.kardex.data.models.DebtHistory
import juan.suyon.kardex.data.models.Invesment
import juan.suyon.kardex.data.models.ProductHistory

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
