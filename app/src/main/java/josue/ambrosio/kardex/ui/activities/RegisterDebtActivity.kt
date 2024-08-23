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
import josue.ambrosio.kardex.data.models.Debt
import josue.ambrosio.kardex.data.models.DebtHistory
import josue.ambrosio.kardex.databinding.ActivityRegisterDebtBinding
import josue.ambrosio.kardex.ui.adapters.DebtAdapter
import josue.ambrosio.kardex.ui.general.HeaderInclude
import josue.ambrosio.kardex.ui.viewModels.DebtViewModel

class RegisterDebtActivity : HeaderInclude() {

    private lateinit var binding: ActivityRegisterDebtBinding
    private lateinit var debtViewModel: DebtViewModel
    private lateinit var adapter: DebtAdapter

    private var allDebts: List<Debt> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterDebtBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupHeader()

        debtViewModel = ViewModelProvider(this).get(DebtViewModel::class.java)

        adapter = DebtAdapter(
            onDebtClick = { debt -> },
            onEditClick = { debt -> showDialogEditDebt(debt) },
            onEditClick2 = { debt -> showDialogEditDebt2(debt) },
            onLargeClick = { debt -> deleteDebt(debt.id, debt.name)}
        )

        binding.recyclerViewDebt.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewDebt.adapter = adapter

        debtViewModel.debts.observe(this, Observer { debts ->
            debts?.let {
                allDebts = it
                adapter.submitList(it)
            }
        })

        binding.edtBuscarDebt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val query = s.toString()
                val filteredDebts = if (query.isEmpty()) {
                    allDebts
                } else {
                    allDebts.filter { debt ->
                        val combinedString = "${debt.name} ${debt.lastName}"
                        combinedString.contains(query, ignoreCase = true)
                    }
                }
                adapter.submitList(filteredDebts)
            }
        })

        binding.btnAddDebt.setOnClickListener {
            showDialogAddDebt()
        }
    }

    private fun showDialogAddDebt() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_debt, null)
        val edtNameDebt = dialogView.findViewById<EditText>(R.id.edtNameDebt)
        val edtLastNameDebt = dialogView.findViewById<EditText>(R.id.edtLastNameDebt)
        val edtDebt = dialogView.findViewById<EditText>(R.id.edtDebt)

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
            val debtName = edtNameDebt.text.toString()
            val debtLastName = edtLastNameDebt.text.toString()
            val debtDebtString = edtDebt.text.toString()
            val debtDebt = debtDebtString.toDoubleOrNull() ?: 0.0

            if (debtName.isNotEmpty() && debtLastName.isNotEmpty() && debtDebt != null) {
                val debt = Debt(
                    name = debtName,
                    lastName = debtLastName,
                    amount = debtDebt
                )
                debtViewModel.addDebt(debt)

                val debtHistory = DebtHistory(
                    debt = debt,
                    amount = debtDebt,
                    action = "added"
                )
                debtViewModel.addDebtHistory(debtHistory)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showDialogEditDebt(debt: Debt) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_debt, null)
        val edtName = dialogView.findViewById<EditText>(R.id.edtName)
        val edtDebt = dialogView.findViewById<EditText>(R.id.edtdebt)
        val edtMoney = dialogView.findViewById<EditText>(R.id.edtMoney)

        edtName.setText("${debt.name} ${debt.lastName}")
        edtDebt.setText(debt.amount.toString())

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

        dialogView.findViewById<Button>(R.id.btnPayment)?.setOnClickListener {
            val moneyString = edtMoney.text.toString()
            val money = moneyString.toDoubleOrNull() ?: 0.0

            if (money > debt.amount) {
                AlertDialog.Builder(this)
                    .setTitle("Monto Excedido")
                    .setMessage("No se puede pagar más de la deuda pendiente. El monto máximo permitido es S/${debt.amount}.")
                    .setPositiveButton("OK", null)
                    .show()
            }else{
                if (money > 0) {
                    val updatedDebt = debt.copy(
                        amount = debt.amount - money,
                        fhUpdate = System.currentTimeMillis()
                    )
                    debtViewModel.updateDebt(updatedDebt)

                    val debtHistory = DebtHistory(
                        debt = debt,
                        amount = money,
                        action = "payment"
                    )
                    debtViewModel.addDebtHistory(debtHistory)
                    dialog.dismiss()
                }
            }
        }

        dialogView.findViewById<Button>(R.id.btnIncrement)?.setOnClickListener {
            val moneyString = edtMoney.text.toString()
            val money = moneyString.toDoubleOrNull() ?: 0.0
            if (money > 0) {
                val updatedDebt = debt.copy(
                    amount = debt.amount + money,
                    fhUpdate = System.currentTimeMillis()
                )
                debtViewModel.updateDebt(updatedDebt)

                val debtHistory = DebtHistory(
                    debt = debt,
                    amount = money,
                    action = "increment"
                )
                debtViewModel.addDebtHistory(debtHistory)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showDialogEditDebt2(debt: Debt) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_debt2, null)
        val edtName = dialogView.findViewById<EditText>(R.id.edtName)
        val edtLastName = dialogView.findViewById<EditText>(R.id.edtLastName)

        edtName.setText(debt.name)
        edtLastName.setText(debt.lastName)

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

        dialogView.findViewById<Button>(R.id.btnUpdate)?.setOnClickListener {
            val name = edtName.text.toString()
            val lastName = edtLastName.text.toString()
            if (name.isNotEmpty() && lastName.isNotEmpty()){
                val updatedDebt = debt.copy(
                    name = name,
                    lastName = lastName
                )
                debtViewModel.updateDebt(updatedDebt)
            }
            dialog.dismiss()
            }
        dialog.show()
    }

    private fun deleteDebt(id: Int, name: String){
        AlertDialog.Builder(this)
            .setTitle("¿Deseas eliminar a $name?")
            .setMessage("¿Estás seguro de que deseas eliminar a esta persona? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { dialog, _ ->
                debtViewModel.deleteDebt(id)
                debtViewModel.deleteDebtHistory(id)
                Toast.makeText(this, "Persona eliminada", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}
