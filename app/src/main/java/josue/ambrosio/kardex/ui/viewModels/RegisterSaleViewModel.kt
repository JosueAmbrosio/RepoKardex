package josue.ambrosio.kardex.ui.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import josue.ambrosio.kardex.data.AppDatabase
import josue.ambrosio.kardex.data.models.Category
import josue.ambrosio.kardex.data.models.Product
import kotlinx.coroutines.launch

class RegisterSaleViewModel(application: Application) : AndroidViewModel(application) {
    private val categoryDao = AppDatabase.getDatabase(application).categoryDao()
    private val productDao = AppDatabase.getDatabase(application).productDao()

    val categories: LiveData<List<Category>> = categoryDao.getAllCategories()
    private val _productsByCategory = MutableLiveData<List<Product>>()
    val productsByCategory: LiveData<List<Product>> get() = _productsByCategory

    fun fetchProductsByCategoryId(categoryId: Int) {
        viewModelScope.launch {
            val products = productDao.getProductsByCategoryId(categoryId).value
            _productsByCategory.postValue(products ?: emptyList())
        }
    }

    fun getProductsByCategoryId(categoryId: Int): LiveData<List<Product>> {
        return productDao.getProductsByCategoryId(categoryId)
    }
}
