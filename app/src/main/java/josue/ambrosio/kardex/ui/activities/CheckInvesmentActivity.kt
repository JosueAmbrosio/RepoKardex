package josue.ambrosio.kardex.ui.activities

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.text.Html
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.NumberPicker
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import josue.ambrosio.kardex.R
import josue.ambrosio.kardex.data.AppDatabase
import josue.ambrosio.kardex.data.models.Invesment
import josue.ambrosio.kardex.databinding.ActivityCheckInvesmentBinding
import josue.ambrosio.kardex.ui.general.HeaderInclude
import josue.ambrosio.kardex.ui.viewModels.InvesmentViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class CheckInvesmentActivity : HeaderInclude() {

    private lateinit var binding: ActivityCheckInvesmentBinding
    private lateinit var invesmentViewModel: InvesmentViewModel
    private lateinit var db: AppDatabase
    private var selectedMonth: Int = 0
    private var selectedYear: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckInvesmentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupHeader()

        invesmentViewModel = ViewModelProvider(this).get(InvesmentViewModel::class.java)
        db = AppDatabase.getDatabase(this)

        setupSpinner()

        binding.imgSelectDate.setOnClickListener {
            showMonthYearDialog()
        }

        binding.btnNewInvestment.setOnClickListener {
            showDialogAddInvesment()
        }
    }

    private fun showMonthYearDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_select_month_year, null)
        val npMonth = dialogView.findViewById<NumberPicker>(R.id.npMonth)
        val npYear = dialogView.findViewById<NumberPicker>(R.id.npYear)

        val monthNames = arrayOf(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        )
        npMonth.minValue = 0
        npMonth.maxValue = monthNames.size - 1
        npMonth.displayedValues = monthNames

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        npYear.minValue = 2020
        npYear.maxValue = currentYear
        npYear.value = currentYear

        val dialog = AlertDialog.Builder(this)
            .setTitle("Seleccionar mes y año")
            .setView(dialogView)
            .setPositiveButton("Aceptar") { _, _ ->
                selectedMonth = npMonth.value + 1
                selectedYear = npYear.value
                loadInvestmentDataByMonthYear(selectedMonth, selectedYear)
                updateSpinnerText()
            }
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.show()
    }

    private fun updateSpinnerText() {
        val monthNames = arrayOf(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        )
        val selectedMonthName = monthNames[selectedMonth - 1]
        val spinnerText = "$selectedMonthName $selectedYear"

        val updatedOptions = mutableListOf(spinnerText)
        updatedOptions.addAll(listOf("Últimos 30 días", "Últimos 90 días", "Último año"))

        (binding.spnOption.adapter as ArrayAdapter<String>).apply {
            clear()
            addAll(updatedOptions)
            notifyDataSetChanged()
        }

        binding.spnOption.setSelection(0)
    }

    private fun loadInvestmentDataByMonthYear(month: Int, year: Int) {
        lifecycleScope.launch {
            val calendar = Calendar.getInstance()
            calendar.set(year, month - 1, 1)
            val startTime = calendar.timeInMillis
            calendar.set(year, month, 1)
            val endTime = calendar.timeInMillis

            val totalInvestment = getTotalInvestment(startTime, endTime)
            val totalSales = getTotalSales(startTime, endTime)
            val totalDebt = getTotalDebt(startTime, endTime)
            val netGain = totalSales - totalDebt
            val isOlder =  netGain - totalInvestment

            withContext(Dispatchers.Main) {
                binding.tvInvesment.text = Html.fromHtml("<b>Inversión: </b>S/$totalInvestment")
                binding.tvGainWithDebt.text = Html.fromHtml("<b>Dinero de los productos: </b>S/$totalSales")
                binding.tvDebtAmount.text = Html.fromHtml("<b>Dinero en deuda: </b>S/$totalDebt")
                binding.tvNetGain.text = Html.fromHtml("<b>Ganancia neta: </b>S/$netGain")

                binding.tvMsg.text = Html.fromHtml("<b>Aún no se recupera la inversión,<br>falta </b>S/${-1 * isOlder}")
                binding.tvMsg.visibility = if (isOlder < 0) View.VISIBLE else View.GONE            }
        }
    }

    private fun setupSpinner() {
        val options = mutableListOf("Últimos 30 días", "Últimos 90 días", "Último año", "Desde el inicio")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnOption.adapter = adapter

        binding.spnOption.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> loadInvestmentData(30)
                    1 -> loadInvestmentData(90)
                    2 -> loadInvestmentData(365)
                    3 -> loadInvestmentData(0)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
            }
        }
    }

    private fun loadInvestmentData(days: Int) {
        lifecycleScope.launch {
            val currentTime = System.currentTimeMillis()
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = currentTime
            calendar.add(Calendar.DAY_OF_YEAR, -days)
            val startTime: Long

            if (days == 0) {
                startTime = 0
            } else {
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = currentTime
                calendar.add(Calendar.DAY_OF_YEAR, -days)
                startTime = calendar.timeInMillis
            }

            val totalInvestment = if (days == 0) {
                getTotalInvestmentAllTime()
            } else {
                getTotalInvestment(startTime, currentTime)
            }

            val totalSales = getTotalSales(startTime, currentTime)
            val totalDebt = getTotalDebt(startTime, currentTime)
            val netGain = totalSales - totalDebt
            val isOlder =  netGain -totalInvestment

            withContext(Dispatchers.Main) {
                binding.tvInvesment.text = Html.fromHtml("<b>Inversión: </b>S/$totalInvestment")
                binding.tvGainWithDebt.text = Html.fromHtml("<b>Dinero de los productos: </b>S/$totalSales")
                binding.tvDebtAmount.text = Html.fromHtml("<b>Dinero en deuda: </b>S/$totalDebt")
                binding.tvNetGain.text = Html.fromHtml("<b>Ganancia neta: </b>S/$netGain")

                binding.tvMsg.text = Html.fromHtml("<b>Aún no se recupera la inversión,<br>falta </b>S/${-1 * isOlder}")
                binding.tvMsg.visibility = if (isOlder < 0) View.VISIBLE else View.GONE
            }
        }
    }

    private fun showDialogAddInvesment() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_new_invesment, null)
        val edtMoney = dialogView.findViewById<EditText>(R.id.edtMoney)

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
            val invesmentString = edtMoney.text.toString()
            if (invesmentString.isNotEmpty()) {
                val invesment = invesmentString.toDouble()
                val newInvesment = Invesment(invesment = invesment)

                invesmentViewModel.addInvesment(newInvesment)

                binding.spnOption.setSelection(0)
                loadInvestmentData(30)

                dialog.dismiss()
            } else {
                edtMoney.error = "Por favor ingresa un monto válido"
            }
        }
        dialog.show()
    }

    private suspend fun getTotalInvestment(startTime: Long, endTime: Long): Double {
        return withContext(Dispatchers.IO) {
            db.invesmentDao().getTotalInvestment(startTime, endTime)
        }
    }

    private suspend fun getTotalSales(startTime: Long, endTime: Long): Double {
        return withContext(Dispatchers.IO) {
            db.saleDao().getTotalSales(startTime, endTime)
        }
    }

    private suspend fun getTotalDebt(startTime: Long, endTime: Long): Double {
        return withContext(Dispatchers.IO) {
            db.debtDao().getTotalDebt(startTime, endTime)
        }
    }

    private suspend fun getTotalInvestmentAllTime(): Double {
        return withContext(Dispatchers.IO) {
            db.invesmentDao().getTotalInvestmentAllTime()
        }
    }
}
