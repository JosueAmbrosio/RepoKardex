package briefcase.pro.kardex.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import briefcase.pro.kardex.databinding.ActivityDebtHistoryBinding
import briefcase.pro.kardex.ui.adapters.DebtHistoryAdapter
import briefcase.pro.kardex.ui.viewModels.DebtViewModel

class DebtHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDebtHistoryBinding
    private lateinit var debtHistoryViewModel: DebtViewModel
    private lateinit var adapter: DebtHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDebtHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        debtHistoryViewModel = ViewModelProvider(this).get(DebtViewModel::class.java)

        adapter = DebtHistoryAdapter()

        binding.recyclerViewDebt.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewDebt.adapter = adapter

        debtHistoryViewModel.debtsHistory.observe(this, { DebtsHistory ->
            DebtsHistory?.let {
                adapter.submitList(it)
            }
        })
    }
}