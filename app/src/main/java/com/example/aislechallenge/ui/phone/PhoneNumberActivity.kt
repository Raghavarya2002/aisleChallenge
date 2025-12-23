package com.example.aislechallenge.ui.phone

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.aislechallenge.R
import com.example.aislechallenge.databinding.ActivityPhoneNumberBinding
import com.example.aislechallenge.data.repository.AisleRepository
import com.example.aislechallenge.ui.otp.OtpActivity

class PhoneNumberActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPhoneNumberBinding
    private val viewModel: PhoneNumberViewModel by viewModels {
        PhoneNumberViewModelFactory(AisleRepository())
    }
    private var formattedPhoneNumber: String = ""

    companion object {
        const val EXTRA_PHONE_NUMBER = "extra_phone_number"
        private const val PHONE_NUMBER_LENGTH = 10
        private const val PLUS_SYMBOL = "+"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhoneNumberBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupClickListeners()
        observeViewModel()
    }

    /** Setup click listeners for UI elements */
    private fun setupClickListeners() {
        binding.btnContinue.setOnClickListener {
            val countryCode = binding.etCountryCode.text.toString().trim()
            val phoneNumber = binding.etPhoneNumber.text.toString().trim()
            
            if (validateInput(countryCode, phoneNumber)) {
                val formattedCountryCode = if (countryCode.startsWith(PLUS_SYMBOL)) countryCode else "$PLUS_SYMBOL$countryCode"
                formattedPhoneNumber = "$formattedCountryCode$phoneNumber"
                viewModel.loginWithPhone(formattedPhoneNumber)
            }
        }
    }

    /** Validate user input for country code and phone number */
    private fun validateInput(countryCode: String, phoneNumber: String): Boolean {
        return when {
            countryCode.isEmpty() -> {
                Toast.makeText(this, getString(R.string.enter_country_code), Toast.LENGTH_SHORT).show()
                false
            }
            phoneNumber.length != PHONE_NUMBER_LENGTH -> {
                Toast.makeText(this, getString(R.string.enter_valid_phone), Toast.LENGTH_SHORT).show()
                false
            }
            else -> true
        }
    }

    /** Observe ViewModel LiveData for API responses */
    private fun observeViewModel() {
        viewModel.loginResult.observe(this) { result ->
            result.onSuccess {
                val intent = Intent(this, OtpActivity::class.java).apply {
                    putExtra(EXTRA_PHONE_NUMBER, formattedPhoneNumber)
                }
                startActivity(intent)
            }.onFailure { error ->
                Toast.makeText(this, error.message ?: getString(R.string.login_failed), Toast.LENGTH_SHORT).show()
            }
        }
    }
}

class PhoneNumberViewModelFactory(private val repository: AisleRepository) :
    ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PhoneNumberViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PhoneNumberViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

