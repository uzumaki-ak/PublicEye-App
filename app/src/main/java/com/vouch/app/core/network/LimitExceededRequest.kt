package com.vouch.app.core.network

import com.google.gson.annotations.SerializedName

data class LimitExceededRequest(
    @SerializedName("packageName") val packageName: String
)
