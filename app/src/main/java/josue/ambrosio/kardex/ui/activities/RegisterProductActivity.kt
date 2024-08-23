package josue.ambrosio.kardex.ui.activities

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import josue.ambrosio.kardex.R
import josue.ambrosio.kardex.data.models.Product
import josue.ambrosio.kardex.data.models.ProductHistory
import josue.ambrosio.kardex.data.models.Sale
import josue.ambrosio.kardex.databinding.ActivityRegisterProductBinding
import josue.ambrosio.kardex.ui.adapters.ProductAdapter
import josue.ambrosio.kardex.ui.general.HeaderInclude
import josue.ambrosio.kardex.ui.viewModels.ProductViewModel
import josue.ambrosio.kardex.ui.viewModels.SaleViewModel

class RegisterProductActivity : HeaderInclude() {

    private lateinit var binding: ActivityRegisterProductBinding
    private lateinit var productViewModel: ProductViewModel
    private lateinit var saleViewModel: SaleViewModel

    private lateinit var adapter: ProductAdapter

    private var categoryId: Int? = null
    private var allProducts: List<Product> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupHeader()

        productViewModel = ViewModelProvider(this).get(ProductViewModel::class.java)
        saleViewModel = ViewModelProvider(this).get(SaleViewModel::class.java)

        adapter = ProductAdapter (
            onProductClick = { product ->  },
            onEditClick = { product ->
                val intent = Intent(this, EditProductActivity::class.java).apply {
                    putExtra("PRODUCT_ID", product.id)
                    putExtra("PRODUCT_NAME", product.name)
                    putExtra("PRODUCT_DESCRIPTION", product.description)
                    putExtra("PRODUCT_AMOUNT", product.amount)
                    putExtra("PRODUCT_PRICE", product.price)
                    putExtra("PRODUCT_CATEGORY_ID", product.categoryId)
                }
                startActivity(intent) },
            onNewSale = { product -> showDialogSaleProduct(product) },
            onLongClick = { product ->  deleteProduct(product.id, product.name)}
        )

        binding.recyclerViewProduct.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewProduct.adapter = adapter

        categoryId = intent.getIntExtra("CATEGORY_ID", -1).takeIf { it != -1 }
        val productName = intent.getStringExtra("CATEGORY_NAME")
        binding.tvNameCategory.text = productName ?: "Error"

        categoryId?.let { id ->
            productViewModel.getProductsByCategoryId(id).observe(this, Observer { products ->
                products?.let {
                    allProducts = it
                    adapter.submitList(it)
                }
            })
        }

        binding.tvBuscarProduct.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val query = s.toString()
                val filteredProducts = if (query.isEmpty()) {
                    allProducts
                } else {
                    allProducts.filter { product ->
                        product.name.contains(query, ignoreCase = true)
                    }
                }
                adapter.submitList(filteredProducts)
            }
        })

        binding.btnAddProduct.setOnClickListener {
            showDialogAddProduct()
        }

    }

    private fun showDialogAddProduct() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_product, null)
        val edtNameProduct = dialogView.findViewById<EditText>(R.id.edtNameProduct)
        val edtPriceProduct = dialogView.findViewById<EditText>(R.id.edtPriceProduct)
        val edtAmount = dialogView.findViewById<EditText>(R.id.edtAmount)

        val dialog = AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setView(dialogView)
            .create()

        // Crear un botón de cerrar programáticamente
        val closeButton = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            setBackgroundColor(Color.TRANSPARENT)
            setColorFilter(Color.GRAY)
            setOnClickListener {
                dialog.dismiss()
            }
        }

        val container = FrameLayout(this).apply {
            addView(dialogView)
            addView(closeButton, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.END
                marginEnd = 16
            })
        }

        dialog.setView(container)

        dialogView.findViewById<Button>(R.id.btnSave)?.setOnClickListener {
            val productName = edtNameProduct.text.toString()
            val productPriceString = edtPriceProduct.text.toString()
            val productPrice = productPriceString.toDoubleOrNull() ?: 0.0
            val productAmountString = edtAmount.text.toString()
            val productAmount = productAmountString.toIntOrNull() ?: 0

            if (productName.isNotEmpty() && categoryId != null) {
                val product = Product(
                    name = productName,
                    price = productPrice,
                    amount = productAmount,
                    categoryId = categoryId!!
                )
                productViewModel.addProduct(product)

                val productHistory = ProductHistory(
                    productName = productName,
                    price = productPrice,
                    quantity = productAmount,
                    productId = product.id!!
                )
                productViewModel.addProductHistory(productHistory)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showDialogSaleProduct(product: Product) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_sale_product, null)
        val edtNameProduct = dialogView.findViewById<EditText>(R.id.edtNameProduct)
        val edtPriceProduct = dialogView.findViewById<EditText>(R.id.edtPriceProduct)
        val edtStockProduct = dialogView.findViewById<EditText>(R.id.edtStockProduct)
        val edtAmount = dialogView.findViewById<EditText>(R.id.edtAmount)

        edtNameProduct.setText(product.name)
        edtPriceProduct.setText(product.price.toString())
        edtStockProduct.setText(product.amount.toString())

        val dialog = AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setView(dialogView)
            .create()

        // Crear un botón de cerrar programáticamente
        val closeButton = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            setBackgroundColor(Color.TRANSPARENT)
            setColorFilter(Color.GRAY)
            setOnClickListener {
                dialog.dismiss()
            }
        }

        val container = FrameLayout(this).apply {
            addView(dialogView)
            addView(closeButton, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.END
                marginEnd = 16
            })
        }

        dialog.setView(container)

        dialogView.findViewById<Button>(R.id.btnSale)?.setOnClickListener {
            val productName = edtNameProduct.text.toString()
            val productPriceString = edtPriceProduct.text.toString()
            val productPrice = productPriceString.toDoubleOrNull() ?: 0.0
            val productAmountString = edtAmount.text.toString()
            val productAmount = productAmountString.toIntOrNull() ?: 0

            if (productAmount > product.amount) {
                AlertDialog.Builder(this)
                    .setTitle("Cantidad Excedida")
                    .setMessage("La cantidad solicitada supera el stock disponible. Por favor, ingrese una cantidad válida.")
                    .setPositiveButton("OK", null)
                    .show()
            } else if (productAmount > 0) {
                val totalPrice = productPrice * productAmount
                val sale = Sale(
                    productId = product.id,
                    productName = productName,
                    quantity = productAmount,
                    price = productPrice,
                    totalPrice = totalPrice
                )
                saleViewModel.addSale(sale)
                if (productName.isNotEmpty() && product.id != null) {
                    val newAmount = product.amount - productAmount
                    val updatedProduct = Product(
                        id = product.id,
                        name = productName,
                        price = product.price,
                        amount = newAmount,
                        categoryId = product.categoryId,
                        fhUpdate = System.currentTimeMillis()
                    )
                    productViewModel.updateProduct(updatedProduct)
                }
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun deleteProduct(id: Int, name: String){
        AlertDialog.Builder(this)
            .setTitle("¿Deseas eliminar $name?")
            .setMessage("¿Estás seguro de que deseas eliminar este producto? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { dialog, _ ->
                productViewModel.deleteProduct(id)
                productViewModel.deleteProductHistory(id)
                Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show()
                categoryId?.let { id ->
                    productViewModel.getProductsByCategoryId(id).observe(this, Observer { products ->
                        allProducts = products ?: emptyList()
                        adapter.submitList(allProducts)
                    })
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }


}
