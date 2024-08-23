package josue.ambrosio.kardex.ui.viewModels

import android.app.Application
import androidx.lifecycle.*
import josue.ambrosio.kardex.data.AppDatabase
import josue.ambrosio.kardex.data.models.Debt
import josue.ambrosio.kardex.data.models.DebtHistory
import kotlinx.coroutines.launch
import java.util.Calendar

class DebtViewModel(application: Application) : AndroidViewModel(application) {
    private val debtDao = AppDatabase.getDatabase(application).debtDao()
    private val debtHistoryDao = AppDatabase.getDatabase(application).debtHistoryDao()
    val debts: LiveData<List<Debt>> = debtDao.getAllDebts()
    val debtsHistory: LiveData<List<DebtHistory>> = debtHistoryDao.getAllDebtsHistory()

    private val _searchQuery = MutableLiveData<String>()
    private val _selectedDate = MutableLiveData<Long>()

    val filteredDebtsHistory: LiveData<List<DebtHistory>> = MediatorLiveData<List<DebtHistory>>().apply {
        addSource(debtsHistory) { debtsHistoryList ->
            value = filterDebts(debtsHistoryList, _searchQuery.value, _selectedDate.value)
        }
        addSource(_searchQuery) { query ->
            value = filterDebts(debtsHistory.value, query, _selectedDate.value)
        }
        addSource(_selectedDate) { date ->
            value = filterDebts(debtsHistory.value, _searchQuery.value, date)
        }
    }

    fun addDebt(debt: Debt) {
        viewModelScope.launch {
            debtDao.insert(debt)
        }
    }

    fun updateDebt(debt: Debt){
        viewModelScope.launch {
            debtDao.update(debt)
        }
    }

    fun addDebtHistory(debt: DebtHistory) {
        viewModelScope.launch {
            debtHistoryDao.insert(debt)
        }
    }

    fun deleteDebt(debtId: Int){
        viewModelScope.launch {
            debtDao.deleteDebtById(debtId)
        }
    }

    fun deleteDebtHistory(debtId: Int){
        viewModelScope.launch {
            debtHistoryDao.deleteDebtById(debtId)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedDate(dateInMillis: Long) {
        _selectedDate.value = dateInMillis
    }

    private fun filterDebts(
        debtsHistory: List<DebtHistory>?,
        query: String?,
        dateInMillis: Long?
    ): List<DebtHistory> {
        if (debtsHistory == null) return emptyList()

        var filteredList = debtsHistory

        if (!query.isNullOrEmpty()) {
            filteredList = filteredList.filter {
                val combinedString = "${it.debt.name} ${it.debt.lastName}"
                combinedString.contains(query, ignoreCase = true)
            }
        }

        if (dateInMillis != null) {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = dateInMillis

            val day = calendar.get(Calendar.DAY_OF_MONTH)
            val month = calendar.get(Calendar.MONTH)
            val year = calendar.get(Calendar.YEAR)

            filteredList = filteredList.filter {
                val debtDate = Calendar.getInstance()
                debtDate.timeInMillis = it.fhStart

                val debtDay = debtDate.get(Calendar.DAY_OF_MONTH)
                val debtMonth = debtDate.get(Calendar.MONTH)
                val debtYear = debtDate.get(Calendar.YEAR)

                debtDay == day && debtMonth == month && debtYear == year
            }
        }

        return filteredList
    }


}
