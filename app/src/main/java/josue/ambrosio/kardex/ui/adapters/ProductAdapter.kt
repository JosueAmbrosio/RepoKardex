package josue.ambrosio.kardex.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import josue.ambrosio.kardex.data.models.Debt
import josue.ambrosio.kardex.data.models.Product
import josue.ambrosio.kardex.databinding.ItemProductBinding

class ProductAdapter(
    private val onProductClick: (Product) -> Unit,
    private val onEditClick: (Product) -> Unit,
    private val onNewSale: (Product) -> Unit,
    private val onLongClick: (Product) -> Unit
) : ListAdapter<Product, ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding, onEditClick, onNewSale, onLongClick)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = getItem(position)
        holder.bind(product)
        holder.itemView.setOnClickListener { onProductClick(product) }
        holder.itemView.setOnLongClickListener{
            onLongClick(product)
            true
        }
    }

    class ProductViewHolder(
        private val binding: ItemProductBinding,
        private val onEditClick: (Product) -> Unit,
        private val onNewSale: (Product) -> Unit,
        private val onLongClick: (Product) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product) {
            binding.tvNameProduct.text = product.name
            binding.tvPriceProduct.text = "S/${product.price.toString()}"
            binding.imgPencil.setOnClickListener{ onEditClick(product) }
            binding.imgBuy.setOnClickListener{ onNewSale(product) }
            itemView.setOnLongClickListener() {
                onLongClick(product)
                true
            }
        }
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}
