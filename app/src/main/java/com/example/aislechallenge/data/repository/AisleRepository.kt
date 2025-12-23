package com.example.aislechallenge.data.repository

import com.example.aislechallenge.data.api.RetrofitClient
import com.example.aislechallenge.data.model.Note
import com.example.aislechallenge.data.model.OtpVerifyRequest
import com.example.aislechallenge.data.model.OtpVerifyResponse
import com.example.aislechallenge.data.model.PhoneLoginRequest
import com.example.aislechallenge.data.model.PhoneLoginResponse

class AisleRepository {
    private val apiService = RetrofitClient.apiService

    companion object {
        private const val BEARER_PREFIX = "Bearer "
        private const val UNKNOWN_ERROR = "Unknown error"
        private const val NETWORK_ERROR_PREFIX = "Network error: "
    }

    /** Call phone login API */
    suspend fun loginWithPhone(number: String): Result<PhoneLoginResponse> {
        return try {
            val response = apiService.loginWithPhone(PhoneLoginRequest(number))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string() ?: UNKNOWN_ERROR
                Result.failure(Exception("Login failed: ${response.code()} - $errorBody"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("$NETWORK_ERROR_PREFIX${e.message}"))
        }
    }

    /** Call OTP verification API */
    suspend fun verifyOtp(number: String, otp: String): Result<OtpVerifyResponse> {
        return try {
            val response = apiService.verifyOtp(OtpVerifyRequest(number.trim(), otp))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string() ?: UNKNOWN_ERROR
                Result.failure(Exception("OTP verification failed: ${response.code()} - $errorBody"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("$NETWORK_ERROR_PREFIX${e.message}"))
        }
    }

    /** Call notes API with authentication token */
    suspend fun getNotes(token: String): Result<Note> {
        return try {
            val response = apiService.getNotes("$BEARER_PREFIX$token")
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string() ?: UNKNOWN_ERROR
                Result.failure(Exception("Failed to fetch notes: ${response.code()} - $errorBody"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("$NETWORK_ERROR_PREFIX${e.message}"))
        }
    }
}

