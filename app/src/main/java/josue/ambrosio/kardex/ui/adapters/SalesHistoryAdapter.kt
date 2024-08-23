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
import josue.ambrosio.kardex.data.models.Sale
import java.text.SimpleDateFormat
import java.util.*

class SalesHistoryAdapter : ListAdapter<Sale, SalesHistoryAdapter.SaleViewHolder>(SalesComparator()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SaleViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_sale, parent, false)
        return SaleViewHolder(view)
    }

    override fun onBindViewHolder(holder: SaleViewHolder, position: Int) {
        val sale = getItem(position)
        holder.bind(sale)
    }

    class SaleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val productNameTextView: TextView = itemView.findViewById(R.id.tvProductName)
        private val quantityTextView: TextView = itemView.findViewById(R.id.tvQuantity)
        private val priceTextView: TextView = itemView.findViewById(R.id.tvPrice)
        private val totalPriceTextView: TextView = itemView.findViewById(R.id.tvTotalPrice)
        private val dateTextView: TextView = itemView.findViewById(R.id.tvDate)
        private val hourTextView: TextView = itemView.findViewById(R.id.tvHour)

        fun bind(sale: Sale) {
            productNameTextView.text = Html.fromHtml("<b>Nombre del producto:</b> ${sale.productName}")
            quantityTextView.text = Html.fromHtml(
                "<b>Se ${if (sale.quantity > 1) "vendieron" else "vendió"}:</b> ${sale.quantity} ${if (sale.quantity > 1) "productos" else "producto"}"
            )
            priceTextView.text = Html.fromHtml("<b>Precio:</b> S/${sale.price}")
            totalPriceTextView.text = Html.fromHtml("<b>Total:</b> S/${sale.totalPrice}")

            // Format the date and time
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val date = Date(sale.date)
            val formattedDate = dateFormat.format(date)
            val formattedTime = timeFormat.format(date)

            dateTextView.text = Html.fromHtml("<b>Se vendió el:</b> ${formattedDate}")
            hourTextView.text = Html.fromHtml("<b>Hora:</b> ${formattedTime}")
        }
    }

    class SalesComparator : DiffUtil.ItemCallback<Sale>() {
        override fun areItemsTheSame(oldItem: Sale, newItem: Sale): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Sale, newItem: Sale): Boolean {
            return oldItem == newItem
        }
    }
}
