package josue.ambrosio.kardex.ui.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import josue.ambrosio.kardex.R
import josue.ambrosio.kardex.databinding.ActivityDebtHistoryBinding
import josue.ambrosio.kardex.ui.adapters.DebtHistoryAdapter
import josue.ambrosio.kardex.ui.viewModels.DebtViewModel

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