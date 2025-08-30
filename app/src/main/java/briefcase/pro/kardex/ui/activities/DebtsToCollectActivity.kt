package briefcase.pro.kardex.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import briefcase.pro.kardex.R
import briefcase.pro.kardex.data.models.Debt
import briefcase.pro.kardex.databinding.ActivityDebtsToCollectBinding
import briefcase.pro.kardex.databinding.ItemDebtCollectBinding
import briefcase.pro.kardex.ui.viewModels.DebtViewModel
import java.text.SimpleDateFormat
import java.util.*

class DebtsToCollectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDebtsToCollectBinding
    private lateinit var debtViewModel: DebtViewModel

    private val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    // DIFF definido aquí (una única vez) y reutilizado por todos los adapters.
    private val DEBT_DIFF = object : DiffUtil.ItemCallback<Debt>() {
        override fun areItemsTheSame(oldItem: Debt, newItem: Debt) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Debt, newItem: Debt) = oldItem == newItem
    }

    private val overdueAdapter = DebtCollectAdapter(
        onClick = { showDebtDetails(it) }
    )
    private val todayAdapter = DebtCollectAdapter(
        onClick = { showDebtDetails(it) }
    )
    private val upcomingAdapter = DebtCollectAdapter(
        onClick = { showDebtDetails(it) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDebtsToCollectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupLists()
        setupViewModelObservers()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Cobranzas"
            setDisplayHomeAsUpEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupLists() {
        binding.rvOverdue.apply {
            layoutManager = LinearLayoutManager(this@DebtsToCollectActivity)
            adapter = overdueAdapter
        }
        binding.rvToday.apply {
            layoutManager = LinearLayoutManager(this@DebtsToCollectActivity)
            adapter = todayAdapter
        }
        binding.rvUpcoming.apply {
            layoutManager = LinearLayoutManager(this@DebtsToCollectActivity)
            adapter = upcomingAdapter
        }
    }

    private fun setupViewModelObservers() {
        debtViewModel = ViewModelProvider(this).get(DebtViewModel::class.java)

        // Atrasados
        debtViewModel.overdueDebts().observe(this, Observer { list ->
            overdueAdapter.submitList(list)
            val total = list.sumOf { it.amount }
            binding.tvOverdueTotal.text = "Total: ${formatMoney(total)}"
            binding.tvOverdueCount.text = "(${list.size})"
            binding.emptyOverdue.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        })

        // Hoy
        debtViewModel.debtsToCollectToday().observe(this, Observer { list ->
            todayAdapter.submitList(list)
            val total = list.sumOf { it.amount }
            binding.tvTodayTotal.text = "Total: ${formatMoney(total)}"
            binding.tvTodayCount.text = "(${list.size})"
            binding.emptyToday.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        })

        // Próximos
        debtViewModel.upcomingDebts().observe(this, Observer { list ->
            upcomingAdapter.submitList(list.sortedBy { it.nextPaymentDate ?: Long.MAX_VALUE })
            val total = list.sumOf { it.amount }
            binding.tvUpcomingTotal.text = "Total: ${formatMoney(total)}"
            binding.tvUpcomingCount.text = "(${list.size})"
            binding.emptyUpcoming.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        })
    }

    private fun formatMoney(value: Double): String {
        return "S/ ${"%.2f".format(Locale.US, value)}"
    }

    private fun formatDate(ms: Long?): String =
        ms?.let { dateFormatter.format(Date(it)) } ?: "-"

    private fun showDebtDetails(debt: Debt) {
        val msg = buildString {
            appendLine("Nombre: ${debt.name} ${debt.lastName}")
            appendLine("Pendiente: ${formatMoney(debt.amount)}")
            appendLine("Próximo pago: ${formatDate(debt.nextPaymentDate)}")
            if (!debt.description.isNullOrBlank()) {
                appendLine()
                appendLine("Descripción:")
                appendLine(debt.description)
            }
        }

        AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setTitle("Detalle de cobranza")
            .setMessage(msg)
            .setPositiveButton("Ir a Deudas") { d, _ ->
                startActivity(Intent(this, RegisterDebtActivity::class.java))
                d.dismiss()
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    // ---------- Adapter ----------
    private inner class DebtCollectAdapter(
        private val onClick: (Debt) -> Unit
    ) : ListAdapter<Debt, DebtCollectAdapter.DebtVH>(DEBT_DIFF) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DebtVH {
            val inflater = LayoutInflater.from(parent.context)
            val binding = ItemDebtCollectBinding.inflate(inflater, parent, false)
            return DebtVH(binding)
        }

        override fun onBindViewHolder(holder: DebtVH, position: Int) {
            holder.bind(getItem(position))
        }

        inner class DebtVH(private val b: ItemDebtCollectBinding) : RecyclerView.ViewHolder(b.root) {
            fun bind(item: Debt) {
                b.tvName.text = "${item.name} ${item.lastName}"
                b.tvAmount.text = formatMoney(item.amount)
                b.tvDate.text = formatDate(item.nextPaymentDate)
                if (item.description.isNullOrBlank()) {
                    b.tvDescription.visibility = View.GONE
                } else {
                    b.tvDescription.visibility = View.VISIBLE
                    b.tvDescription.text = item.description
                }
                b.root.setOnClickListener { onClick(item) }
            }
        }
    }
}
