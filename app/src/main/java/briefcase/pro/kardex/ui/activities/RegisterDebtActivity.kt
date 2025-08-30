package briefcase.pro.kardex.ui.activities

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import briefcase.pro.kardex.R
import briefcase.pro.kardex.data.models.Debt
import briefcase.pro.kardex.data.models.DebtHistory
import briefcase.pro.kardex.databinding.ActivityRegisterDebtBinding
import briefcase.pro.kardex.ui.adapters.DebtAdapter
import briefcase.pro.kardex.ui.general.HeaderInclude
import briefcase.pro.kardex.ui.viewModels.DebtViewModel
import java.text.SimpleDateFormat
import java.util.*

class RegisterDebtActivity : HeaderInclude() {

    private lateinit var binding: ActivityRegisterDebtBinding
    private lateinit var debtViewModel: DebtViewModel
    private lateinit var adapter: DebtAdapter

    private var allDebts: List<Debt> = emptyList()
    private val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterDebtBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupHeader()

        debtViewModel = ViewModelProvider(this).get(DebtViewModel::class.java)

        adapter = DebtAdapter(
            onDebtClick = { debt ->
                val nextPayment = debt.nextPaymentDate?.let {
                    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it))
                } ?: "No definido"

                val message = """
            📝 ${if (debt.description.toString().isNotEmpty()) debt.description else "Sin descripción"}
            
            💰 Pendiente: S/${debt.amount}
            📅 Próximo pago: $nextPayment
        """.trimIndent()

                AlertDialog.Builder(this)
                    .setTitle("${debt.name} ${debt.lastName}")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show()
            },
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
        val edtDatePay = dialogView.findViewById<EditText>(R.id.edtDatePay)
        val edtDescription = dialogView.findViewById<EditText>(R.id.edtDescription)

        // Configurar DatePicker con restricción
        edtDatePay.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    edtDatePay.setText(dateFormatter.format(selectedDate.time))
                    edtDatePay.tag = selectedDate.timeInMillis
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.datePicker.minDate = calendar.timeInMillis
            datePicker.show()
        }

        val dialog = AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setView(dialogView)
            .create()

        // Botón de cerrar
        val closeButton = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            setBackgroundColor(Color.TRANSPARENT)
            setColorFilter(Color.GRAY)
            setOnClickListener { dialog.dismiss() }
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
            val debtDebt = edtDebt.text.toString().toDoubleOrNull() ?: 0.0
            val paymentDate = edtDatePay.tag as? Long
            val description = edtDescription.text.toString()

            if (debtName.isEmpty() || debtLastName.isEmpty() || debtDebt <= 0 || paymentDate == null) {
                Toast.makeText(this, "Completa todos los campos y selecciona una fecha válida", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val debt = Debt(
                name = debtName,
                lastName = debtLastName,
                amount = debtDebt,
                nextPaymentDate = paymentDate,
                description = description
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

        dialog.show()
    }

    private fun showDialogEditDebt(debt: Debt) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_debt, null)
        val edtName = dialogView.findViewById<EditText>(R.id.edtName)
        val edtDebt = dialogView.findViewById<EditText>(R.id.edtDebt)
        val edtMoney = dialogView.findViewById<EditText>(R.id.edtMoney)
        val edtPaymentDate = dialogView.findViewById<EditText>(R.id.edtPaymentDate)
        val layoutPaymentDate = dialogView.findViewById<LinearLayout>(R.id.layoutPaymentDate)

        edtName.setText("${debt.name} ${debt.lastName}")
        edtDebt.setText(debt.amount.toString())

        // Configurar DatePicker (no permitir fechas pasadas)
        edtPaymentDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    edtPaymentDate.setText(dateFormatter.format(selectedDate.time))
                    edtPaymentDate.tag = selectedDate.timeInMillis
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.datePicker.minDate = calendar.timeInMillis // 🔒 no fechas pasadas
            datePicker.show()
        }

        // Escuchar cambios en el monto ingresado para ocultar/mostrar fecha
        edtMoney.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val money = s.toString().toDoubleOrNull() ?: 0.0
                if (money == debt.amount) {
                    layoutPaymentDate.visibility = LinearLayout.GONE
                    edtPaymentDate.text.clear()
                    edtPaymentDate.tag = null
                } else if (money in 0.0..debt.amount) {
                    layoutPaymentDate.visibility = LinearLayout.VISIBLE
                    edtPaymentDate.text.clear() // 👈 obligar a seleccionar nueva fecha
                    edtPaymentDate.tag = null
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        val dialog = AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setView(dialogView)
            .create()

        // Botón cerrar
        val closeButton = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            setBackgroundColor(Color.TRANSPARENT)
            setColorFilter(Color.GRAY)
            setOnClickListener { dialog.dismiss() }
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
            val money = edtMoney.text.toString().toDoubleOrNull() ?: 0.0

            if (money > debt.amount) {
                AlertDialog.Builder(this)
                    .setTitle("Monto Excedido")
                    .setMessage("No se puede pagar más de la deuda pendiente. El monto máximo permitido es S/${debt.amount}.")
                    .setPositiveButton("OK", null)
                    .show()
            } else if (money > 0) {
                if (money < debt.amount && edtPaymentDate.tag == null) {
                    Toast.makeText(this, "Debes seleccionar la fecha de próximo pago", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val newDate = if (money == debt.amount) null else edtPaymentDate.tag as Long

                val updatedDebt = debt.copy(
                    amount = debt.amount - money,
                    fhUpdate = System.currentTimeMillis(),
                    nextPaymentDate = newDate
                )
                debtViewModel.updateDebt(updatedDebt)

                val debtHistory = DebtHistory(
                    debt = debt,
                    amount = money,
                    action = "payment"
                )
                debtViewModel.addDebtHistory(debtHistory)

                if (money == debt.amount) {
                    AlertDialog.Builder(this)
                        .setTitle("Deuda completada")
                        .setMessage("${debt.name} ${debt.lastName} ha terminado con su cuota.")
                        .setPositiveButton("OK") { dialog, _ ->
                            debtViewModel.deleteDebt(debt.id)
                            debtViewModel.deleteDebtHistory(debt.id)
                            dialog.dismiss()
                        }
                        .show()
                }

                dialog.dismiss()
            }
        }

        // Botón Incremento
        dialogView.findViewById<Button>(R.id.btnIncrement)?.setOnClickListener {
            val money = edtMoney.text.toString().toDoubleOrNull() ?: 0.0
            val newDate = edtPaymentDate.tag as? Long ?: debt.nextPaymentDate

            if (money > 0) {
                val updatedDebt = debt.copy(
                    amount = debt.amount + money,
                    fhUpdate = System.currentTimeMillis(),
                    nextPaymentDate = newDate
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
        val edtDescription = dialogView.findViewById<EditText>(R.id.edtDescription)

        edtName.setText(debt.name)
        edtLastName.setText(debt.lastName)
        edtDescription.setText(debt.description) // ✔️ Cargar descripción actual

        val dialog = AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setView(dialogView)
            .create()

        val closeButton = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            setBackgroundColor(Color.TRANSPARENT)
            setColorFilter(Color.GRAY)
            setOnClickListener { dialog.dismiss() }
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
            val description = edtDescription.text.toString() // ✔️ Tomar nueva descripción

            if (name.isNotEmpty() && lastName.isNotEmpty()){
                val updatedDebt = debt.copy(
                    name = name,
                    lastName = lastName,
                    description = description // ✔️ Guardar descripción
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
