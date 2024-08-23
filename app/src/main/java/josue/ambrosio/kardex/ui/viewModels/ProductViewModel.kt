package josue.ambrosio.kardex.ui.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import josue.ambrosio.kardex.data.AppDatabase
import josue.ambrosio.kardex.data.models.Product
import josue.ambrosio.kardex.data.models.ProductHistory
import kotlinx.coroutines.launch
import java.util.Calendar

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val productDao = AppDatabase.getDatabase(application).productDao()
    private val productHistoryDao = AppDatabase.getDatabase(application).productHistoryDao()
    val products: LiveData<List<Product>> = productDao.getAllProducts()
    val productsHistory: LiveData<List<ProductHistory>> = productHistoryDao.getAllProductsHistory()

    private val _searchQuery = MutableLiveData<String>()
    private val _selectedDate = MutableLiveData<Long>()

    val filteredProductHistory: LiveData<List<ProductHistory>> = MediatorLiveData<List<ProductHistory>>().apply {
        addSource(productsHistory) { productHistoryList ->
            value = filterProducts(productHistoryList, _searchQuery.value, _selectedDate.value)
        }
        addSource(_searchQuery) { query ->
            value = filterProducts(productsHistory.value, query, _selectedDate.value)
        }
        addSource(_selectedDate) { date ->
            value = filterProducts(productsHistory.value, _searchQuery.value, date)
        }
    }

    fun getProductsByCategoryId(categoryId: Int): LiveData<List<Product>> {
        return productDao.getProductsByCategoryId(categoryId)
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            productDao.insert(product)
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            productDao.update(product)
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            productDao.deleteProductById(id)
        }
    }

    fun deleteProductHistory(id: Int) {
        viewModelScope.launch {
            productHistoryDao.deleteProductById(id)
        }
    }

    fun addProductHistory(productHistory: ProductHistory){
        viewModelScope.launch {
            productHistoryDao.insert(productHistory)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedDate(dateInMillis: Long) {
        _selectedDate.value = dateInMillis
    }

    private fun filterProducts(
        productsHistory: List<ProductHistory>?,
        query: String?,
        dateInMillis: Long?
    ): List<ProductHistory> {
        if (productsHistory == null) return emptyList()

        var filteredList = productsHistory

        if (!query.isNullOrEmpty()) {
            filteredList = filteredList.filter { it.productName.contains(query, ignoreCase = true) }
        }

        if (dateInMillis != null) {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = dateInMillis

            val day = calendar.get(Calendar.DAY_OF_MONTH)
            val month = calendar.get(Calendar.MONTH)
            val year = calendar.get(Calendar.YEAR)

            filteredList = filteredList.filter {
                val productDate = Calendar.getInstance()
                productDate.timeInMillis = it.fhStart

                val productDay = productDate.get(Calendar.DAY_OF_MONTH)
                val productMonth = productDate.get(Calendar.MONTH)
                val productYear = productDate.get(Calendar.YEAR)

                productDay == day && productMonth == month && productYear == year
            }
        }

        return filteredList
    }
}
