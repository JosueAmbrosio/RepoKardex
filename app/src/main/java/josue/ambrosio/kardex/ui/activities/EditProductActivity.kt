package josue.ambrosio.kardex.ui.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import josue.ambrosio.kardex.data.models.Product
import josue.ambrosio.kardex.data.models.ProductHistory
import josue.ambrosio.kardex.databinding.ActivityEditProductBinding
import josue.ambrosio.kardex.ui.general.HeaderInclude
import josue.ambrosio.kardex.ui.viewModels.ProductViewModel

class EditProductActivity : HeaderInclude() {

    private lateinit var binding: ActivityEditProductBinding
    private lateinit var productViewModel: ProductViewModel

    private var productId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupHeader()

        productViewModel = ViewModelProvider(this).get(ProductViewModel::class.java)

        getIntents()

        binding.btnUpdate.setOnClickListener {
            updateInformation()
            Toast.makeText(this, "Información actualizada", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getIntents() {
        productId = intent.getIntExtra("PRODUCT_ID", -1)
        val productName = intent.getStringExtra("PRODUCT_NAME")
        val productDescription = intent.getStringExtra("PRODUCT_DESCRIPTION")
        val productAmount = intent.getIntExtra("PRODUCT_AMOUNT", -1)
        val productPrice = intent.getDoubleExtra("PRODUCT_PRICE", 0.00)
        val productCategoryId = intent.getIntExtra("PRODUCT_CATEGORY_ID", -1)

        binding.tvNameCategory.text = "Editando $productName"
        binding.edtName.setText(productName)
        binding.edtStock.setText(productAmount.toString())
        binding.edtPrice.setText(productPrice.toString())

        if (productDescription != null || productDescription != ""){
            binding.edtDescrption.setText(productDescription)
        }
    }


    private fun updateInformation() {
        val name = binding.edtName.text.toString()
        val description = binding.edtDescrption.text.toString()
        val price = binding.edtPrice.text.toString().toDoubleOrNull() ?: 0.0
        val amount = intent.getIntExtra("PRODUCT_AMOUNT", -1)
        val newAmount = binding.edtStock.text.toString().toIntOrNull() ?: 0
        val categoryId = intent.getIntExtra("PRODUCT_CATEGORY_ID", -1)

        if (name.isNotEmpty() && productId != null) {
            val product = Product(
                id = productId!!,
                name = name,
                description = description,
                price = price,
                amount = newAmount,
                categoryId = categoryId,
                fhUpdate = System.currentTimeMillis()
            )
            productViewModel.updateProduct(product)

            if (newAmount > amount){
                val productHistory = ProductHistory(
                    productName = name,
                    price = price,
                    quantity = newAmount - amount,
                    productId = product.id!!
                )
                productViewModel.addProductHistory(productHistory)
            }

        }
    }
}
