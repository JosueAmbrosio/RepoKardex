package briefcase.pro.kardex.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import briefcase.pro.kardex.databinding.ActivitySalesHistoryBinding
import briefcase.pro.kardex.ui.adapters.ProductHistoryAdapter
import briefcase.pro.kardex.ui.adapters.SalesHistoryAdapter
import briefcase.pro.kardex.ui.viewModels.ProductViewModel
import briefcase.pro.kardex.ui.viewModels.SaleViewModel

class SalesHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySalesHistoryBinding
    private lateinit var saleViewModel: SaleViewModel
    private lateinit var productViewModel: ProductViewModel
    private lateinit var salesAdapter: SalesHistoryAdapter
    private lateinit var productAdapter: ProductHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySalesHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        saleViewModel = ViewModelProvider(this).get(SaleViewModel::class.java)
        productViewModel = ViewModelProvider(this).get(ProductViewModel::class.java)

        salesAdapter = SalesHistoryAdapter()
        productAdapter = ProductHistoryAdapter()

        binding.recyclerViewSalesHistory.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewSalesHistory.adapter = salesAdapter

        binding.recyclerViewProductHistory.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewProductHistory.adapter = productAdapter

        saleViewModel.allSales.observe(this, { sales ->
            sales?.let {
                salesAdapter.submitList(it)
            }
        })

        productViewModel.productsHistory.observe(this, { productsHistory ->
            productsHistory?.let {
                productAdapter.submitList(it)
            }
        })
    }
}
