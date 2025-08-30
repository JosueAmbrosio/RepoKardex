package briefcase.pro.kardex.ui.general

import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import briefcase.pro.kardex.R
import briefcase.pro.kardex.databinding.HeaderBinding

abstract class HeaderInclude : AppCompatActivity() {

    private lateinit var binding: HeaderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    protected fun setupHeader() {
        val headerView = findViewById<LinearLayout>(R.id.header)

        if (headerView != null) {
            binding = HeaderBinding.bind(headerView)
            binding.imgBack.setOnClickListener {
                finish()
            }
        } else {
            throw NullPointerException("Missing required view with ID: R.id.header")
        }
    }
}
