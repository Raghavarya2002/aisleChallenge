package com.example.aislechallenge.ui.phone

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aislechallenge.data.model.PhoneLoginResponse
import com.example.aislechallenge.data.repository.AisleRepository
import kotlinx.coroutines.launch

class PhoneNumberViewModel(private val repository: AisleRepository) : ViewModel() {

    private val _loginResult = MutableLiveData<Result<PhoneLoginResponse>>()
    val loginResult: LiveData<Result<PhoneLoginResponse>> = _loginResult

    fun loginWithPhone(number: String) {
        viewModelScope.launch {
            _loginResult.value = repository.loginWithPhone(number)
        }
    }
}

