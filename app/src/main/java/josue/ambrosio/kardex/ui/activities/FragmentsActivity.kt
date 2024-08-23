package josue.ambrosio.kardex.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import josue.ambrosio.kardex.R
import josue.ambrosio.kardex.databinding.ActivityFragmentsBinding
import josue.ambrosio.kardex.ui.general.HeaderInclude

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
