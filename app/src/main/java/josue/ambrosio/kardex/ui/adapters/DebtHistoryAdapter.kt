package josue.ambrosio.kardex.ui.adapters

import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import josue.ambrosio.kardex.R
import josue.ambrosio.kardex.data.models.DebtHistory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DebtHistoryAdapter : ListAdapter<DebtHistory, DebtHistoryAdapter.DebtHistoryViewHolder>(DebtHistoryComparator()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DebtHistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_debt_history, parent, false)
        return DebtHistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: DebtHistoryViewHolder, position: Int) {
        val debt = getItem(position)
        holder.bind(debt)
    }

    class DebtHistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val debtNameTextView: TextView = itemView.findViewById(R.id.tvText)

        fun bind(debtHistory: DebtHistory) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val date = Date(debtHistory.fhStart)
            val formattedDate = dateFormat.format(date)
            val formattedTime = timeFormat.format(date)

            val message = when (debtHistory.action) {
                "payment" -> "<b>${debtHistory.debt.name} ${debtHistory.debt.lastName}</b> pagó <b>S/${debtHistory.amount}</b> de su deuda que era <b>S/${debtHistory.debt.amount}</b> el día <b>${formattedDate} a las ${formattedTime}</b> y ahora tiene una deuda de <b>S/${debtHistory.debt.amount - debtHistory.amount}</b>."
                "increment" -> "<b>${debtHistory.debt.name} ${debtHistory.debt.lastName}</b> incrementó <b>S/${debtHistory.amount}</b> a su deuda que era <b>S/${debtHistory.debt.amount}</b> el día <b>${formattedDate} a las ${formattedTime}</b> y ahora tiene una deuda de <b>S/${debtHistory.debt.amount + debtHistory.amount}</b>."
                "added" -> "Se agregó una nueva deuda de <b>S/${debtHistory.amount}</b> a nombre de <b>${debtHistory.debt.name} ${debtHistory.debt.lastName}</b> el día <b>${formattedDate} a las ${formattedTime}</b>."
                else -> ""
            }

            debtNameTextView.text = Html.fromHtml(message)

        }
    }

    class DebtHistoryComparator : DiffUtil.ItemCallback<DebtHistory>() {
        override fun areItemsTheSame(oldItem: DebtHistory, newItem: DebtHistory): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: DebtHistory, newItem: DebtHistory): Boolean {
            return oldItem == newItem
        }
    }
}
