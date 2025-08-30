package briefcase.pro.kardex.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import briefcase.pro.kardex.databinding.ActivityMainBinding
import briefcase.pro.kardex.ui.general.scheduleDebtReminderAt6PM

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        scheduleDebtReminderAt6PM(this)

        binding.linearProductRegister.setOnClickListener{
            goRegisterProduct()
        }

        binding.linearRegisterDebt.setOnClickListener{
            goRegisterDebt()
        }

        binding.linearCheckInvestment.setOnClickListener{
            goCheckInvesment()
        }

        binding.linearCheckHistory.setOnClickListener{
            goHistory()
        }

        binding.linearCollectToday.setOnClickListener {
            goCollectToday()
        }
    }

    private fun goRegisterProduct(){
        startActivity(Intent(this, RegisterCategoryActivity::class.java))
    }

    private fun goRegisterDebt(){
        startActivity(Intent(this, RegisterDebtActivity::class.java))
    }

    private fun goCheckInvesment(){
        startActivity(Intent(this, CheckInvesmentActivity::class.java))
    }

    private fun goHistory(){
        startActivity(Intent(this, FragmentsActivity::class.java))
    }

    private fun goCollectToday(){
        startActivity(Intent(this, DebtsToCollectActivity::class.java))
    }
}