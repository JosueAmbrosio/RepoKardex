package josue.ambrosio.kardex.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import josue.ambrosio.kardex.data.models.Debt
import josue.ambrosio.kardex.databinding.ItemDebtBinding

class DebtAdapter(
    private val onDebtClick: (Debt) -> Unit,
    private val onEditClick: (Debt) -> Unit,
    private val onEditClick2: (Debt) -> Unit,
    private val onLargeClick: (Debt) -> Unit
) : ListAdapter<Debt, DebtAdapter.DebtViewHolder>(DebtDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DebtViewHolder {
        val binding = ItemDebtBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DebtViewHolder(binding, onEditClick, onEditClick2, onLargeClick)
    }

    override fun onBindViewHolder(holder: DebtViewHolder, position: Int) {
        val debt = getItem(position)
        holder.bind(debt)
        holder.itemView.setOnClickListener { onDebtClick(debt) }
        holder.itemView.setOnLongClickListener {
            onLargeClick(debt)
            true
        }
    }

    class DebtViewHolder(
        private val binding: ItemDebtBinding,
        private val onEditClick: (Debt) -> Unit,
        private val onEditClick2: (Debt) -> Unit,
        private val onLargeClick: (Debt) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(debt: Debt) {
            binding.tvNameDebt.text = "${debt.name} ${debt.lastName}"
            binding.tvPriceProduct.text = "S/${debt.amount}"
            binding.imgPencil.setOnClickListener { onEditClick2(debt) }
            binding.imgPayment.setOnClickListener { onEditClick(debt) }
            itemView.setOnLongClickListener {
                onLargeClick(debt)
                true
            }
        }
    }

    class DebtDiffCallback : DiffUtil.ItemCallback<Debt>() {
        override fun areItemsTheSame(oldItem: Debt, newItem: Debt): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Debt, newItem: Debt): Boolean {
            return oldItem == newItem
        }
    }
}
