package josue.ambrosio.kardex.ui.fragments

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import josue.ambrosio.kardex.databinding.FragmentDebtHistoryBinding
import josue.ambrosio.kardex.ui.adapters.DebtHistoryAdapter
import josue.ambrosio.kardex.ui.viewModels.DebtViewModel
import java.util.Calendar

class DebtHistoryFragment : Fragment() {

    private lateinit var binding: FragmentDebtHistoryBinding
    private lateinit var debtHistoryViewModel: DebtViewModel
    private lateinit var adapter: DebtHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDebtHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        debtHistoryViewModel = ViewModelProvider(this).get(DebtViewModel::class.java)
        adapter = DebtHistoryAdapter()

        binding.recyclerViewDebt.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewDebt.adapter = adapter

        debtHistoryViewModel.filteredDebtsHistory.observe(viewLifecycleOwner, { debtsHistory ->
            debtsHistory?.let {
                adapter.submitList(it)
            }
        })

        binding.edtBuscarProduct.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                debtHistoryViewModel.setSearchQuery(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.imgSelectDate.setOnClickListener {
            showDatePickerDialog()
        }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
            val selectedDate = Calendar.getInstance()
            selectedDate.set(selectedYear, selectedMonth, selectedDay)
            debtHistoryViewModel.setSelectedDate(selectedDate.timeInMillis)
        }, year, month, day)

        datePickerDialog.show()
    }
}
