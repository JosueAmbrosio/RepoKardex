package briefcase.pro.kardex.ui.activities

import android.os.Bundle
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import briefcase.pro.kardex.R
import briefcase.pro.kardex.databinding.ActivityFragmentsBinding
import briefcase.pro.kardex.ui.general.HeaderInclude

class FragmentsActivity : HeaderInclude() {

    private lateinit var binding: ActivityFragmentsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFragmentsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupHeader()

        val navController = findNavController(R.id.nav_host_fragment)
        binding.navView.setupWithNavController(navController)

        val fragmentId = intent.getIntExtra("FRAGMENT_ID", R.id.saleHistoryFragment)
        if (fragmentId != R.id.saleHistoryFragment) {
            navController.navigate(fragmentId)
        }
    }
}
