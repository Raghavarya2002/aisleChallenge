package com.example.aislechallenge.ui.otp

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.aislechallenge.R
import com.example.aislechallenge.databinding.ActivityOtpBinding
import com.example.aislechallenge.data.repository.AisleRepository
import com.example.aislechallenge.ui.phone.PhoneNumberActivity
import com.example.aislechallenge.ui.notes.NotesActivity

class OtpActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOtpBinding
    private val viewModel: OtpViewModel by viewModels {
        OtpViewModelFactory(AisleRepository())
    }
    private var phoneNumber: String = ""
    private var countDownTimer: CountDownTimer? = null

    companion object {
        const val EXTRA_AUTH_TOKEN = "extra_auth_token"
        private const val TIMER_DURATION_MS = 60000L
        private const val TIMER_INTERVAL_MS = 1000L
        private const val SECONDS_PER_MINUTE = 60
        private const val MILLIS_PER_SECOND = 1000
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        phoneNumber = intent.getStringExtra(PhoneNumberActivity.EXTRA_PHONE_NUMBER) ?: ""
        setupViews()
        setupClickListeners()
        observeViewModel()
        startTimer()
    }

    /** Initialize UI views with data */
    private fun setupViews() {
        binding.tvPhoneNumber.text = phoneNumber
    }

    /** Setup click listeners for buttons */
    private fun setupClickListeners() {
        binding.btnContinue.setOnClickListener {
            if (phoneNumber.isEmpty()) {
                Toast.makeText(this, getString(R.string.phone_missing), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val otp = binding.etOtp.text.toString().trim()
            if (otp.isEmpty()) {
                Toast.makeText(this, getString(R.string.enter_otp_message), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            binding.btnContinue.isEnabled = false
            viewModel.verifyOtp(phoneNumber.trim(), otp)
        }

        binding.ivEdit.setOnClickListener {
            finish()
        }
    }

    /** Observe ViewModel LiveData for OTP verification results */
    private fun observeViewModel() {
        viewModel.verifyResult.observe(this) { result ->
            binding.btnContinue.isEnabled = true
            result.onSuccess { response ->
                val token = response.token
                if (!token.isNullOrBlank()) {
                    val intent = Intent(this, NotesActivity::class.java).apply {
                        putExtra(EXTRA_AUTH_TOKEN, token)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, getString(R.string.invalid_otp), Toast.LENGTH_LONG).show()
                }
            }.onFailure { error ->
                Toast.makeText(this, error.message ?: getString(R.string.otp_verification_failed), Toast.LENGTH_LONG).show()
            }
        }
    }

    /** Start countdown timer for OTP expiry */
    private fun startTimer() {
        countDownTimer = object : CountDownTimer(TIMER_DURATION_MS, TIMER_INTERVAL_MS) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSeconds = (millisUntilFinished / MILLIS_PER_SECOND).toInt()
                val minutes = totalSeconds / SECONDS_PER_MINUTE
                val secs = totalSeconds % SECONDS_PER_MINUTE
                binding.tvTimer.text = getString(R.string.timer_format, minutes, secs)
            }

            override fun onFinish() {
                binding.tvTimer.text = getString(R.string.timer_finished)
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}

class OtpViewModelFactory(private val repository: AisleRepository) :
    ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OtpViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OtpViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

