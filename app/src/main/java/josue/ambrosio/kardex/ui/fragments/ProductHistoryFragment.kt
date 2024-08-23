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
import josue.ambrosio.kardex.databinding.FragmentProductHistoryBinding
import josue.ambrosio.kardex.ui.adapters.ProductHistoryAdapter
import josue.ambrosio.kardex.ui.viewModels.ProductViewModel
import java.util.Calendar

class ProductHistoryFragment : Fragment() {
    private lateinit var binding: FragmentProductHistoryBinding
    private lateinit var productViewModel: ProductViewModel
    private lateinit var productAdapter: ProductHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProductHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        productViewModel = ViewModelProvider(this).get(ProductViewModel::class.java)

        productAdapter = ProductHistoryAdapter()

        binding.recyclerViewProductHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewProductHistory.adapter = productAdapter

        // Observa los datos filtrados y actualiza el adaptador
        productViewModel.filteredProductHistory.observe(viewLifecycleOwner, { productsHistory ->
            productsHistory?.let {
                productAdapter.submitList(it)
            }
        })

        binding.edtBuscarProduct.addTextChangedListener(object : TextWatcher{
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                productViewModel.setSearchQuery(s.toString())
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
            productViewModel.setSelectedDate(selectedDate.timeInMillis)
        }, year, month, day)

        datePickerDialog.show()
    }
}
