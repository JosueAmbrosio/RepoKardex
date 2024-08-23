package josue.ambrosio.kardex.ui.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import josue.ambrosio.kardex.data.AppDatabase
import josue.ambrosio.kardex.data.models.Invesment
import kotlinx.coroutines.launch

class InvesmentViewModel(application: Application) : AndroidViewModel(application) {
    private val invesmentDao = AppDatabase.getDatabase(application).invesmentDao()
    val invesments: LiveData<List<Invesment>> = invesmentDao.getAllInvesments()

    fun addInvesment(invesment: Invesment){
        viewModelScope.launch {
            invesmentDao.insert(invesment)
        }
    }

}