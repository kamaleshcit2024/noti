package com.noti.app.data.remote

import com.noti.app.data.remote.dto.LlmRequest
import com.noti.app.data.remote.dto.LlmResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface LlmApiService {
    @POST("chat/completions")
    suspend fun complete(
        @Header("Authorization") authorization: String,
        @Body request: LlmRequest
    ): LlmResponse
}