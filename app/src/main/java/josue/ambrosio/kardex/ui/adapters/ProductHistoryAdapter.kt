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
import josue.ambrosio.kardex.data.models.ProductHistory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProductHistoryAdapter : ListAdapter<ProductHistory, ProductHistoryAdapter.ProductViewHolder>(ProductComparator()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product2, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = getItem(position)
        holder.bind(product)
    }

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val productNameTextView: TextView = itemView.findViewById(R.id.tvProductName)
        private val quantityTextView: TextView = itemView.findViewById(R.id.tvQuantity)
        private val priceTextView: TextView = itemView.findViewById(R.id.tvPrice)
        private val dateTextView: TextView = itemView.findViewById(R.id.tvDate)
        private val hourTextView: TextView = itemView.findViewById(R.id.tvHour)

        fun bind(product: ProductHistory) {
            productNameTextView.text = Html.fromHtml("<b>Se agregaron:</b> ${product.productName}")
            val quantityText = if (product.quantity > 1) "productos" else "producto"
            quantityTextView.text = Html.fromHtml("<b>Cantidad:</b> ${product.quantity} ${quantityText}")
            priceTextView.text = Html.fromHtml("<b>Precio:</b> S/${product.price}")

            // Format the date and time
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val date = Date(product.fhStart)
            val formattedDate = dateFormat.format(date)
            val formattedTime = timeFormat.format(date)

            dateTextView.text = Html.fromHtml("<b>Se agregó el:</b> ${formattedDate}")
            hourTextView.text = Html.fromHtml("<b>Hora:</b> ${formattedTime}")
        }
    }

    class ProductComparator : DiffUtil.ItemCallback<ProductHistory>() {
        override fun areItemsTheSame(oldItem: ProductHistory, newItem: ProductHistory): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ProductHistory, newItem: ProductHistory): Boolean {
            return oldItem == newItem
        }
    }
}
