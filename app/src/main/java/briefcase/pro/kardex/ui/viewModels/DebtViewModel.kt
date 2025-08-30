package briefcase.pro.kardex.ui.viewModels

import android.app.Application
import androidx.lifecycle.*
import briefcase.pro.kardex.data.AppDatabase
import briefcase.pro.kardex.data.models.Debt
import briefcase.pro.kardex.data.models.DebtHistory
import kotlinx.coroutines.launch
import java.util.*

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

    // CRUD básico
    fun addDebt(debt: Debt) = viewModelScope.launch { debtDao.insert(debt) }
    fun updateDebt(debt: Debt) = viewModelScope.launch { debtDao.update(debt) }
    fun deleteDebt(debtId: Int) = viewModelScope.launch { debtDao.deleteDebtById(debtId) }

    // Con historial
    fun addDebtWithHistory(debt: Debt) = viewModelScope.launch {
        debtDao.insert(debt)
        val history = DebtHistory(
            id = 0,
            debt = debt,
            amount = debt.amount,
            fhStart = System.currentTimeMillis(),
            action = "CREACIÓN"
        )
        debtHistoryDao.insert(history)
    }

    fun deleteDebtWithHistory(debt: Debt) = viewModelScope.launch {
        debtDao.deleteDebtById(debt.id)
        val history = DebtHistory(
            id = 0,
            debt = debt,
            amount = 0.0,
            fhStart = System.currentTimeMillis(),
            action = "ELIMINACIÓN"
        )
        debtHistoryDao.insert(history)
    }

    fun registerPayment(debtId: Int, amount: Double, daysToNextPayment: Int? = 30) = viewModelScope.launch {
        val debt = debtDao.getDebtById(debtId)
        debt?.let {
            val newRemaining = it.amount - amount
            val nextPaymentDate: Long? = if (newRemaining > 0 && daysToNextPayment != null) {
                Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, daysToNextPayment) }.timeInMillis
            } else null

            val updatedDebt = it.copy(
                amount = if (newRemaining >= 0) newRemaining else 0.0,
                fhUpdate = System.currentTimeMillis(),
                nextPaymentDate = nextPaymentDate
            )

            debtDao.update(updatedDebt)

            val history = DebtHistory(
                id = 0,
                debt = updatedDebt,
                amount = amount,
                fhStart = System.currentTimeMillis(),
                action = "PAGO"
            )
            debtHistoryDao.insert(history)
        }
    }

    fun addDebtHistory(debtHistory: DebtHistory) = viewModelScope.launch { debtHistoryDao.insert(debtHistory) }
    fun deleteDebtHistory(debtId: Int) = viewModelScope.launch { debtHistoryDao.deleteDebtById(debtId) }

    // Filtros
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setSelectedDate(dateInMillis: Long) { _selectedDate.value = dateInMillis }

    private fun filterDebts(
        debtsHistory: List<DebtHistory>?,
        query: String?,
        dateInMillis: Long?
    ): List<DebtHistory> {
        if (debtsHistory == null) return emptyList()
        var filteredList = debtsHistory

        if (!query.isNullOrEmpty()) {
            val lowerQuery = query.lowercase()
            filteredList = filteredList.filter {
                val name = it.debt.name.lowercase()
                val lastName = it.debt.lastName.lowercase()
                name.contains(lowerQuery) || lastName.contains(lowerQuery)
            }
        }

        if (dateInMillis != null) {
            val calendar = Calendar.getInstance().apply { timeInMillis = dateInMillis }
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            val month = calendar.get(Calendar.MONTH)
            val year = calendar.get(Calendar.YEAR)

            filteredList = filteredList.filter {
                val debtDate = Calendar.getInstance().apply { timeInMillis = it.fhStart }
                debtDate.get(Calendar.DAY_OF_MONTH) == day &&
                        debtDate.get(Calendar.MONTH) == month &&
                        debtDate.get(Calendar.YEAR) == year
            }
        }
        return filteredList
    }

    private fun getStartOfDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun getEndOfDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun debtsToCollectToday(): LiveData<List<Debt>> {
        return debtDao.getDebtsToCollectToday(getStartOfDay(), getEndOfDay())
    }

    fun overdueDebts(): LiveData<List<Debt>> {
        return debtDao.getOverdueDebts(getStartOfDay())
    }

    fun upcomingDebts(): LiveData<List<Debt>> {
        return debtDao.getUpcomingDebts(getEndOfDay())
    }

}
