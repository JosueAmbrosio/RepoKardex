package josue.ambrosio.kardex.ui.activities

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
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
import josue.ambrosio.kardex.ui.adapters.CategoryAdapter
import josue.ambrosio.kardex.ui.viewModels.CategoryViewModel
import josue.ambrosio.kardex.R
import josue.ambrosio.kardex.data.models.Category
import josue.ambrosio.kardex.databinding.ActivityRegisterCategoryBinding
import josue.ambrosio.kardex.ui.general.HeaderInclude

class RegisterCategoryActivity : HeaderInclude() {

    private lateinit var binding: ActivityRegisterCategoryBinding
    private lateinit var categoryViewModel: CategoryViewModel

    private lateinit var adapter: CategoryAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupHeader()

        categoryViewModel = ViewModelProvider(this).get(CategoryViewModel::class.java)

        binding.recyclerViewCategory.layoutManager = LinearLayoutManager(this)

        adapter = CategoryAdapter(
            onCategoryClick = { category ->
                val intent = Intent(this, RegisterProductActivity::class.java).apply {
                    putExtra("CATEGORY_NAME", category.name)
                    putExtra("CATEGORY_ID", category.id)
                }
                startActivity(intent)
            },
            onLongClick = { category -> deleteCategory(category.id, category.name) }
        )
        
        binding.recyclerViewCategory.adapter = adapter

        categoryViewModel.categories.observe(this, Observer { categories ->
            categories?.let { adapter.submitList(it) }
        })

        binding.btnAddCategory.setOnClickListener {
            showDialogAddCategory()
        }

    }

    private fun showDialogAddCategory() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_category, null)
        val edtNameCategory = dialogView.findViewById<EditText>(R.id.edtNameCategory)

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
            val categoryName = edtNameCategory.text.toString()
            if (categoryName.isNotEmpty()) {
                val category = Category(name = categoryName)
                categoryViewModel.addCategory(category)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun deleteCategory(id: Int, name: String){
        AlertDialog.Builder(this)
            .setTitle("¿Deseas eliminar $name?")
            .setMessage("¿Estas seguro que deseas eliminar esta categoria con todos sus productos? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { dialog, _ ->
                categoryViewModel.deleteCategory(id)
                Toast.makeText(this, "Categoria eliminada", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

}
