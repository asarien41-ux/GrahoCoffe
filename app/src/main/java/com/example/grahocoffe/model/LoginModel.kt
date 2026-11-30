package com.example.grahocoffe.model

import com.google.gson.annotations.SerializedName

data class LoginModel(
    val success: Boolean,
    val message: String,
    val nama_lengkap: String?,
    @SerializedName(value = "role", alternate = ["level"])
    val role: String? = null
)

data class BasicResponse(
    val success: Boolean,
    val message: String
)
