package com.example.aislechallenge.data.model

import com.google.gson.annotations.SerializedName

data class OtpVerifyResponse(
    @SerializedName("token")
    val token: String? = null
)

