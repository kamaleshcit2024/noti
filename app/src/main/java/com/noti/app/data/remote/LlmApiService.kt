package com.noti.app.data.remote

import com.noti.app.data.remote.dto.LlmRequest
import com.noti.app.data.remote.dto.LlmResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Url

interface LlmApiService {
    @POST
    suspend fun complete(
        @Url url: String,
        @Header("Authorization") authorization: String,
        @Body request: LlmRequest
    ): LlmResponse
}