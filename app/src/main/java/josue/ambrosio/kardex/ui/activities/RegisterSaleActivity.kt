package josue.ambrosio.kardex.ui.activities

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import josue.ambrosio.kardex.databinding.ActivityRegisterSaleBinding
import josue.ambrosio.kardex.ui.general.HeaderInclude
import josue.ambrosio.kardex.ui.viewModels.RegisterSaleViewModel

class RegisterSaleActivity : HeaderInclude(), AdapterView.OnItemSelectedListener {

    private lateinit var binding: ActivityRegisterSaleBinding
    private lateinit var registerSaleViewModel: RegisterSaleViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterSaleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupHeader()

        registerSaleViewModel = ViewModelProvider(this).get(RegisterSaleViewModel::class.java)

        registerSaleViewModel.categories.observe(this, Observer { categories ->
            if (categories != null && categories.isNotEmpty()) {
                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories.map { it.name })
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spnOptionCategory.adapter = adapter
                binding.spnOptionCategory.onItemSelectedListener = this
            } else {
                binding.spnOptionCategory.adapter = null
            }
        })

        registerSaleViewModel.productsByCategory.observe(this, Observer { products ->
            if (products != null && products.isNotEmpty()) {
                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, products.map { it.name })
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spnOptionProduct.adapter = adapter
            } else {
                binding.spnOptionProduct.adapter = null
                binding.tvPriceProduct.text = "S/000.00"
            }
        })

        binding.spnOptionProduct.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedProduct = registerSaleViewModel.productsByCategory.value?.getOrNull(position)
                selectedProduct?.let {
                    binding.tvPriceProduct.text = "S/${it.price}"
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                binding.tvPriceProduct.text = "S/000.00"
            }
        }
    }

    override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
        if (parent.id == binding.spnOptionCategory.id) {
            val selectedCategory = registerSaleViewModel.categories.value?.getOrNull(position)
            selectedCategory?.let {
                registerSaleViewModel.fetchProductsByCategoryId(it.id)
            }
        }
    }

    override fun onNothingSelected(parent: AdapterView<*>) {
        // No hacer nada
    }
}
