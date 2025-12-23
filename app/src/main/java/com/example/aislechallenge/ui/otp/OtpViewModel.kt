package com.example.aislechallenge.ui.otp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aislechallenge.data.model.OtpVerifyResponse
import com.example.aislechallenge.data.repository.AisleRepository
import kotlinx.coroutines.launch

class OtpViewModel(private val repository: AisleRepository) : ViewModel() {

    private val _verifyResult = MutableLiveData<Result<OtpVerifyResponse>>()
    val verifyResult: LiveData<Result<OtpVerifyResponse>> = _verifyResult

    fun verifyOtp(number: String, otp: String) {
        viewModelScope.launch {
            _verifyResult.value = repository.verifyOtp(number, otp)
        }
    }
}

