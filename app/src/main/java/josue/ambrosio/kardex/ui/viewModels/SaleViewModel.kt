package josue.ambrosio.kardex.ui.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import josue.ambrosio.kardex.data.AppDatabase
import josue.ambrosio.kardex.data.models.Sale
import kotlinx.coroutines.launch
import java.util.Calendar

class SaleViewModel(application: Application) : AndroidViewModel(application) {
    private val saleDao = AppDatabase.getDatabase(application).saleDao()
    val allSales: LiveData<List<Sale>> = saleDao.getAllSales()

    private val _searchQuery = MutableLiveData<String>()
    private val _selectedDate = MutableLiveData<Long>()

    val filteredSales: LiveData<List<Sale>> = MediatorLiveData<List<Sale>>().apply {
        addSource(allSales) { salesList ->
            value = filterSales(salesList, _searchQuery.value, _selectedDate.value)
        }
        addSource(_searchQuery) { query ->
            value = filterSales(allSales.value, query, _selectedDate.value)
        }
        addSource(_selectedDate) { date ->
            value = filterSales(allSales.value, _searchQuery.value, date)
        }
    }

    fun addSale(sale: Sale) {
        viewModelScope.launch {
            saleDao.insertSale(sale)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedDate(dateInMillis: Long) {
        _selectedDate.value = dateInMillis
    }

    private fun filterSales(
        sales: List<Sale>?,
        query: String?,
        dateInMillis: Long?
    ): List<Sale> {
        if (sales == null) return emptyList()

        var filteredList = sales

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
                val saleDate = Calendar.getInstance()
                saleDate.timeInMillis = it.date

                val saleDay = saleDate.get(Calendar.DAY_OF_MONTH)
                val saleMonth = saleDate.get(Calendar.MONTH)
                val saleYear = saleDate.get(Calendar.YEAR)

                saleDay == day && saleMonth == month && saleYear == year
            }
        }

        return filteredList
    }
}
