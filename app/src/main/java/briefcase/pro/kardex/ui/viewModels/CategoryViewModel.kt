package briefcase.pro.kardex.ui.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import briefcase.pro.kardex.data.AppDatabase
import briefcase.pro.kardex.data.models.Category
import kotlinx.coroutines.launch

class CategoryViewModel(application: Application) : AndroidViewModel(application) {
    private val categoryDao = AppDatabase.getDatabase(application).categoryDao()
    val categories: LiveData<List<Category>> = categoryDao.getAllCategories()

    fun addCategory(category: Category) {
        viewModelScope.launch {
            categoryDao.insert(category)
        }
    }

    fun deleteCategory(id: Int){
        viewModelScope.launch {
            categoryDao.deleteCategory(id)
        }
    }

}
