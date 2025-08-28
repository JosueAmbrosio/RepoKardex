package juan.suyon.kardex.ui.activities

import android.os.Bundle
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import juan.suyon.kardex.R
import juan.suyon.kardex.databinding.ActivityFragmentsBinding
import juan.suyon.kardex.ui.general.HeaderInclude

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
