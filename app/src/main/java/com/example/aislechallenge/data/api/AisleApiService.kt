package com.example.aislechallenge.data.api

import com.example.aislechallenge.data.model.Note
import com.example.aislechallenge.data.model.OtpVerifyRequest
import com.example.aislechallenge.data.model.OtpVerifyResponse
import com.example.aislechallenge.data.model.PhoneLoginRequest
import com.example.aislechallenge.data.model.PhoneLoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AisleApiService {
    @POST("users/phone_number_login")
    suspend fun loginWithPhone(@Body request: PhoneLoginRequest): Response<PhoneLoginResponse>

    @POST("users/verify_otp")
    suspend fun verifyOtp(@Body request: OtpVerifyRequest): Response<OtpVerifyResponse>

    @GET("users/test_profile_list")
    suspend fun getNotes(@Header("Authorization") token: String): Response<Note>
}

