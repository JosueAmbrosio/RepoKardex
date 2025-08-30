package briefcase.pro.kardex.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import briefcase.pro.kardex.data.models.Category
import briefcase.pro.kardex.data.models.Debt
import briefcase.pro.kardex.data.models.Product
import briefcase.pro.kardex.data.models.Sale
import briefcase.pro.kardex.data.daos.CategoryDao
import briefcase.pro.kardex.data.daos.DebtDao
import briefcase.pro.kardex.data.daos.DebtHistoryDao
import briefcase.pro.kardex.data.daos.InvesmentDao
import briefcase.pro.kardex.data.daos.ProductDao
import briefcase.pro.kardex.data.daos.ProductHistoryDao
import briefcase.pro.kardex.data.daos.SaleDao
import briefcase.pro.kardex.data.models.Converters
import briefcase.pro.kardex.data.models.DebtHistory
import briefcase.pro.kardex.data.models.Invesment
import briefcase.pro.kardex.data.models.ProductHistory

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
